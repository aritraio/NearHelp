# Presentation & Viva Questionnaire — Adil Mairaj

**Role:** System Architect  
**Slides Covered (`NearHelp_AI_Final_Year-2.pptx.pdf`):**
- **Slide 4:** System Architect — *Three-tier architecture*
- **Slide 5:** System Architect — *How an emergency moves through NearHelp*
- **Slide 6:** System Architect — *Technology stack*
- **Slide 15:** All Members — *Questions and live demonstration*

**Key Files to Know:**
- `docker-compose.yml`, `render.yaml`
- `backend/app/main.py`, `ai_service/app/main.py`
- `docs/architecture/ARCHITECTURE.md`, `SYSTEM_DESIGN.md`, `DATA_FLOW.md`, `DECISIONS.md`
- `docs/decisions/ADR-001` through `ADR-010`

---

## Section 1: Core Presentation Questions (Directly from Your Slides)

### Q1. Walk us through your three-tier architecture on Slide 4. What runs in each tier?
**Model Answer:**
- **Tier 1 — Presentation / Client Layer:** Three interfaces: the native **Android App** (Kotlin + Jetpack Compose), the **Zero-Login Web SOS** page (`/sos`), and the **Admin Command Center** (`/admin`).
- **Tier 2 — Application / Logic Layer:** Two decoupled FastAPI services:
  - **Core Backend (`:8000`)** handling auth, SOS lifecycle, PostGIS matching, WebSocket live tracking, and Firebase FCM push alerts.
  - **AI Microservice (`:8001`)** handling multimodal classification, 4D severity scoring, and the LangGraph crisis assistant.
- **Tier 3 — Data & Cloud Infrastructure Layer:** **PostgreSQL 16 + PostGIS 3.4** (relational & spatial truth), **Redis 7** (24-hour idempotency replay cache + rate limiting), local `/uploads` storage, plus external cloud APIs (Google Gemini, Firebase Auth/FCM, Google Maps/Places).

### Q2. Why do clients use both HTTP and WebSockets (Slide 4)? Why not only HTTP polling or only WebSockets?
**Model Answer:**
- **HTTP (REST)** is used for transactional, idempotent actions where request-response guarantees and retries matter: login, `POST /sos/create` with `Idempotency-Key`, accepting an SOS, resolving/cancelling, and admin approvals.
- **WebSockets (`/ws/tracking/{incident_id}`, `/ws/ai/chat`)** are used for low-latency bidirectional streams during an active rescue: continuous helper/victim GPS coordinates, live ETA updates, arrival milestones (`<= 35 m`), and incident chat without polling overhead.
- When WebSocket drops, clients can also fall back to REST GPS/tracking endpoints (`GET /sos/{id}/tracking`).

### Q3. Walk through the 4 stages of an emergency lifecycle on Slide 5.
**Model Answer:**
1. **Request:** Caller triggers SOS (Android or `/sos`), sending GPS coordinates, symptoms, and a UUID `Idempotency-Key`.
2. **Match:** Backend scores urgency (via AI service), persists the incident, queries PostGIS (`ST_DWithin`) for active volunteers within radius, ranks them (`40%` distance, `35%` skills, `25%` trust), and sends high-priority FCM push alerts.
3. **Coordinate:** A nearby helper accepts (`RESPONDER_ACCEPTED`), opening a shared WebSocket room for real-time status, GPS coordinates, ETA updates, and chat until arrival (`<= 35 m`).
4. **Resolve:** The caller (or admin) closes the incident (`RESOLVED`), recording resolution timestamps, updating the `timeline_events` audit trail, and awarding responder trust-score bonuses under a database row lock.

### Q4. Why did you split the Core Backend and AI Service into two separate FastAPI containers instead of one monolith? (Slides 4 & 6)
**Model Answer:**
- **Dependency & Fault Isolation (ADR-003):** The AI service pulls in `langgraph`, Gemini SDKs, and semantic vectorizers, while the core backend manages transactional PostgreSQL/PostGIS and WebSockets. Keeping them separate means an AI dependency issue or Gemini latency spike does not crash core SOS persistence or tracking.
- **Independent Scaling & Graceful Degradation:** We can scale AI compute independently, and if `:8001` is unreachable (`10s` timeout), the backend's `AIClient` automatically falls back to local deterministic rules so SOS creation still succeeds.

### Q5. What are the four containers in Docker Compose mentioned on Slide 6?
**Model Answer:**
In `docker-compose.yml`:
1. `nearhelp_postgis` (`postgis/postgis:16-3.4-alpine`, port `5432`) — PostgreSQL 16 + PostGIS 3.4.
2. `nearhelp_redis` (`redis:7-alpine`, port `6379`, `--appendonly yes`) — Idempotency cache & rate limiting.
3. `nearhelp_backend` (`./backend`, port `8000`) — Core FastAPI API + `/sos` & `/admin` static SPAs.
4. `nearhelp_ai_service` (`./ai_service`, port `8001`) — LangGraph & AI triage service.

---

## Section 2: Technical Deep-Dive Questions

### Q6. Why did you choose FastAPI over Django or Flask, and native Kotlin/Compose over Flutter or React Native?
**Model Answer:**
- **FastAPI (ADR-001):** Native `async/await` aligns with `asyncpg` PostgreSQL queries, WebSocket rooms, and concurrent `httpx` calls to the AI service and Firebase; Pydantic v2 provides strict schema validation and automatic OpenAPI `/docs`.
- **Native Android + Jetpack Compose (ADR-006):** Emergency apps depend heavily on OS-level permissions, FusedLocationProvider, Firebase Cloud Messaging wakeups (`EmergencyAlertOverlay`), `EncryptedSharedPreferences`, and Google Maps/Places SDKs — native Kotlin avoids cross-platform bridge delays and plugin fragility.

### Q7. Why are `/sos` and `/admin` built as vanilla HTML/CSS/JS inside the backend instead of a separate Next.js frontend?
**Model Answer:**
- Earlier planning docs envisioned a separate Next.js `admin_dashboard/`, which would require a second build pipeline, CORS configuration, and separate hosting.
- Serving `/sos` and `/admin` directly from FastAPI (`StaticFiles` / routes in `backend/app/main.py`, ADR-009) gives **zero-CORS same-origin requests**, strict Content Security Policy headers, single-command deployment (ideal for Render / Docker), and instant availability alongside `/docs`.

### Q8. Why does `backend/app/main.py` mount API routes at both `/api/v1/*` and `/api/*`?
**Model Answer:**
- Dual route mounting preserves backwards compatibility across mobile clients, web SPAs, and test/smoke scripts without breaking existing callers during API evolution.

### Q9. How is `render.yaml` configured, and how does cloud deployment differ from local Docker Compose?
**Model Answer:**
- `render.yaml` defines cloud deployment configuration for Render (the live demo URLs `/sos`, `/admin`, `/docs`), normalizing `postgres://` URLs to `postgresql+asyncpg://` in `Settings` (`backend/app/db/session.py`). Unlike local Docker Compose where all 4 containers run on a bridge network (`nearhelp_network`), cloud deployments must point `AI_SERVICE_URL`, `DATABASE_URL`, and `REDIS_URL` to managed/deployed instances and supply real `SECRET_KEY` and `GEMINI_API_KEY` environment variables.

---

## Section 3: Tough Examiner / Audit Questions (Be Ready for These!)

### Q10. *Hard Question:* You claim "Clients use HTTP for requests, WebSockets for live updates," yet on Slide 13 your own audit says live tracking works on only one server worker. Why?
**How to Answer:**
- That is an honest architectural gap we surfaced in our audit: `ws_manager._rooms` and `TrackingService._live_telemetry_cache` live in process memory. While the tracking layer publishes updates to Redis Pub/Sub, there is **no background Redis subscriber loop** yet to broadcast those messages across multiple Uvicorn workers. Today we run a single worker; adding the Redis Pub/Sub subscriber loop (plus externalizing `EmergencyAgentService.sessions` and `routing_service._hazards`) enables horizontal multi-worker scaling.

### Q11. *Hard Question:* In Slide 5, Step 2 says "The backend scores urgency..." before saving/notifying. What happens if the AI service takes 10 seconds to time out during a cardiac arrest?
**How to Answer:**
- Currently `SOSService.create_sos_event()` awaits `ai_client.predict_severity()` (with a `10s` HTTP timeout) *before* committing the `SOSEvent` to PostgreSQL and sending FCM alerts. Our audit (Slide 13, *"Save the SOS first"*) flagged this exact bottleneck: in production, we must persist the incident immediately with a fast default/rule priority, dispatch nearby helpers right away, and run AI enrichment asynchronously in the background.

### Q12. *Hard Question:* We noticed clinical rule logic is duplicated in three places: `ai_service`, `backend/app/services/ai_client.py`, and Android's `AiAgentRepository.kt`. Isn't that an architectural maintenance hazard?
**How to Answer:**
- Yes — we explicitly call that "fallback drift." Duplication was introduced intentionally so the app remains resilient even if `ai_service` or the entire backend is unreachable. The trade-off is that updating a first-aid protocol in `knowledge.py` does not auto-sync to `ai_client.py` or Kotlin (`AiAgentRepository.kt`). Long term, we can generate the backend and Android fallback JSON rules from a single shared canonical protocol file at build time.

### Q13. *Hard Question:* Why did you pick HS256 symmetric JWTs instead of RS256 asymmetric keys, and why are your default Gemini model names inconsistent across backend and AI service?
**How to Answer:**
- Since the Core Backend is the sole token issuer and verifier in our 3-tier topology, **HS256** (`python-jose`) avoids JWKS key-rotation infrastructure overhead for a prototype (whereas RS256 would be needed if external microservices verified tokens independently).
- On model names: `ai_service` defaults to `gemini-2.0-flash`, `backend` config defaults to `gemini-3.5-flash-lite`, and Android lists `gemini-3.5-flash-lite` / `gemini-3.8-flash` — an artifact of iterative updates across components that should be unified into one environment-driven configuration.

### Q14. *Hard Question:* If Redis goes down completely, does SOS creation crash?
**How to Answer:**
- No. `IdempotencyMiddleware` and rate-limiting components include in-memory fallbacks when Redis is unavailable, so single-instance SOS creation continues working, though 24-hour cross-restart replay persistence is lost until Redis recovers.

---

## Section 4: Quick Architecture Cheat Sheet

- **Ports:** Core Backend `:8000` | AI Service `:8001` | PostgreSQL+PostGIS `:5432` | Redis `:6379`
- **API Prefixes:** `/api/v1/*` and `/api/*` | **Web Pages:** `/sos`, `/admin`, `/docs`, `/health`
- **WebSockets:** `/ws/tracking/{incident_id}`, `/ws/ai/chat`
- **4 Docker Containers:** `nearhelp_postgis`, `nearhelp_redis`, `nearhelp_backend`, `nearhelp_ai_service`
- **10 ADRs:** Documented in `docs/decisions/` (`ADR-001` to `ADR-010`)
