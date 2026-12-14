# Presentation & Viva Questionnaire — Plaban Sarkar

**Role:** Backend & Geospatial Lead  
**Slides Covered (`NearHelp_AI_Final_Year-2.pptx.pdf`):**
- **Slide 10:** Backend & Geospatial Lead — *From one SOS to a ranked helper alert*
- **Slide 15:** All Members — *Questions and live demonstration*

**Key Files to Know:**
- `backend/app/services/sos_service.py`, `geo_service.py`, `ranking_service.py`, `tracking_service.py`, `eta_service.py`, `routing_service.py`, `notification_service.py`
- `backend/app/core/middleware.py` (`IdempotencyMiddleware`), `websocket_manager.py`
- `backend/app/api/` (`sos.py`, `tracking_ws.py`, `routing.py`, `facilities.py`)

---

## Section 1: Core Presentation Questions (Directly from Your Slides)

### Q1. How do you prevent duplicate SOS incidents when a distressed user taps repeatedly on an unstable network? (Slide 10)
**Model Answer:**
We enforce **two-layer idempotency** on `POST /api/v1/sos/create`:
1. **HTTP Middleware Layer (`IdempotencyMiddleware` in Redis):** Computes a SHA-256 hash of `method + path + auth + Idempotency-Key + body` and caches responses (`status < 500`) in Redis (with an in-memory fallback) for **24 hours**, returning `X-Idempotent-Replay: true` on network retries.
2. **Database Layer (`SOSService`):** Derives a deterministic **`uuid5(NAMESPACE_URL, "nearhelp:sos:{user}:{key}")`** as the `SOSEvent.id` and stores a SHA-256 payload fingerprint in `metadata_info`. If the client reuses the same `Idempotency-Key` with a *changed* payload (for example, worse symptoms), the backend detects the fingerprint mismatch and returns **`409 Conflict`**.

### Q2. Why does Slide 10 mention "A row lock prevents duplicate closure rewards"?
**Model Answer:**
- When an incident transitions to `RESOLVED`, responder(s) receive trust-score bonuses (`+3.0` / `+5.0` points). If two requests hit `PUT /sos/{id}/resolve` (or `/cancel`) simultaneously, a naive read-then-write could award trust points twice.
- `resolve_sos` and `cancel_sos` in `sos_service.py` acquire a PostgreSQL row-level write lock using SQLAlchemy's **`.with_for_update()`**, enforce owner/admin checks, and reject any second closure attempt with **`409 Conflict`**.

### Q3. Explain how PostGIS finds and ranks nearby helpers on Slide 10.
**Model Answer:**
1. **Spatial & Availability Filtering (`GeoService`):** Queries PostgreSQL/PostGIS using **`ST_DWithin(location::geography, ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)::geography, :radius_meters)`** and filters to volunteers with `is_active = true`, `device_info["available"] = True`, and a fresh GPS heartbeat within **`< 900` seconds (15 minutes)**.
2. **Weighted Ranking (`RankingService`):** Scores every candidate with:
   $$\text{Score} = 0.40 \cdot D + 0.35 \cdot S + 0.25 \cdot R$$
   - **Distance ($D$, 40%):** $1.0 - (\text{distance} / \text{max\_radius})$, clamped to `[0, 1]`.
   - **Skill Match ($S$, 35%):** Overlap ratio with `required_skills`, plus a **`+0.20` bonus** if any matching skill is admin-verified or backed by a badge (capped at `1.20`; defaults to `0.5` if no specific skills are required).
   - **Trust / Reliability ($R$, 25%):** `trust_score / 100.0`.

### Q4. Why do Levels 1–5 target 2, 3, 5, 8, and 15 helpers respectively? (Slide 10)
**Model Answer:**
- Alerting everyone in a 5 km radius for a minor sprain causes alert fatigue and bystander crowding, whereas a Level 5 cardiac arrest or structural fire needs immediate redundancy in case the closest volunteers are busy.
- `RankingService.rank_responders()` scales fan-out by severity: **Level 1 -> 2, Level 2 -> 3, Level 3 -> 5, Level 4 -> 8, Level 5 -> 15** top-ranked helpers, while escalation widens the search radius up to **5 km** (`5,000 m`).

### Q5. How does live tracking and arrival detection work once a helper accepts?
**Model Answer:**
- Both victim and responder connect to WebSocket **`/ws/tracking/{incident_id}`**, immediately receiving `connection_ack` and a `tracking_snapshot` (which includes nearest AED within `10 km` and hospital within `15 km`).
- `TrackingService` reconciles both WebSocket and REST GPS updates using a **newest-wins timestamp cache**, computes ETAs in `eta_service.py` using **`URBAN_TORTUOSITY_FACTOR = 1.35`** (adjusting straight-line geodesic distance for real city street bends), and automatically marks the responder **`ARRIVED`** once distance to the victim drops to **`<= 35` meters**.

---

## Section 2: Technical Deep-Dive Questions

### Q6. Why do you use `ST_DWithin(location::geography, ...)` instead of computing Haversine in Python for all users?
**Model Answer:**
- Computing Haversine in Python requires loading every active user row from the database into memory (`O(N)` scan + Python math). Casting WGS84 coordinates (`SRID 4326`) to `::geography` in PostGIS computes accurate spheroidal distances in meters right inside PostgreSQL and scales with spatial indexing.
- We keep Haversine (`haversine_distance` in `geo_service.py`) as an automatic fallback when running against SQLite in unit tests or for point-to-point distance/ETA math.

### Q7. How does the 3-layer escalation model work (`POST /api/v1/sos/{id}/escalate`)?
**Model Answer:**
- **Layer 1 (`30s` / `45s`):** Expands the search radius (`2x` / `3x`, capped at `5,000 m`) and notifies newly discovered volunteers, logging `radius_expanded` in `timeline_events`.
- **Layer 2 (`>= 60s` unaccepted):** Widens to max `5 km` and sets `auto_call_108_triggered = True`, instructing the client to dial professional services (`108` ambulance / `101` fire / `100` police).
- **Layer 3:** Guides the caller into AI self-care instructions while waiting.

### Q8. How are nearby facilities (AEDs and hospitals) and routes computed?
**Model Answer:**
- `TrackingService` and `FacilityService` surface nearest AEDs (`10 km`) and hospitals (`15 km`) from the `facilities` table.
- `routing_service.py` exposes primary, detour, and AED-waypoint routes plus dynamic community hazard reporting/clearing (`POST/DELETE /api/v1/routing/hazards`).

---

## Section 3: Tough Examiner / Audit Questions (Be Ready for These!)

### Q9. *Hard Question:* Your unit tests run on SQLite, where `ST_DWithin` is stubbed to always return `1`. How do you actually know your PostGIS queries work?
**How to Answer:**
- Acknowledge the exact caveat in `backend/tests/conftest.py` and Slide 13: SQLite cannot run PostGIS spatial math, so `conftest.py` stubs `ST_DWithin -> 1` and `ST_Distance -> 0`. That is why we built **`backend/scripts/device_smoke.py`**, a live two-client HTTP + WebSocket end-to-end smoke script designed to run against the real `postgis/postgis:16-3.4-alpine` Docker container before releases.

### Q10. *Hard Question:* In `GeoService`, you query `location::geography`, while `users` has a `GIST (location)` index on `Geometry(POINT, 4326)`. Does PostgreSQL actually use that index?
**How to Answer:**
- Great catch — our own database audit (`docs/architecture/DATABASE.md`) flagged this! PostgreSQL will **not** automatically use a `geometry` GiST index when the query casts `location::geography` unless you create a functional index `CREATE INDEX ... ON users USING GIST ((location::geography))` (or store the column as `Geography(POINT, 4326)`). Adding that functional geography index is a one-line migration fix before scaling to thousands of users.

### Q11. *Hard Question:* Is the 30s / 60s escalation automatic on the server right now, or does someone have to call an endpoint?
**How to Answer:**
- Right now, `escalate_sos` runs when a client calls `POST /api/v1/sos/{id}/escalate` (documented in `KNOWN_ISSUES.md` and Slide 2 *"automatic escalation — Planned"*). Converting it into an automatic background scheduler (`APScheduler` or Redis delayed queue) is part of pilot hardening.

### Q12. *Hard Question:* What happens in `routing_service.py` if `GOOGLE_MAPS_API_KEY` is not configured? Does it use real road geometry?
**How to Answer:**
- No — when `GOOGLE_MAPS_API_KEY` isn't configured (and in fact `Settings` in `backend/app/core/config.py` doesn't yet expose `GOOGLE_MAPS_API_KEY`), `routing_service.py` falls back to synthetic 4-point polylines with Salt Lake Sector V prototype street names (`Ring Rd`, `Godrej Waterside Access Rd`). Connecting live Google Routes API v2 for real turn-by-turn traffic detours is listed in our Future Scope.

### Q13. *Hard Question:* Why are `GET /api/v1/sos/{id}` and tokenless `WS /ws/tracking/{id}` readable without proving you are the victim or responder?
**How to Answer:**
- We allowed UUID-based read access in the prototype so the Zero-Login Web SOS (`/sos`) and demo tools can reconnect easily, while **mutations** (`chat_message`, `action_log`, `resolve`, `cancel`) strictly require participant/owner/admin authorization. Before a public pilot (Slide 13, *"Harden access"*), we will require a caller/responder session token (or signed incident capability token) on read and WebSocket handshake routes too.

### Q14. *Hard Question:* What is the top line of Slide 10 ("A repeat tap should preserve the incident. A more severe inc...")? What happens when a user *does* re-tap SOS with worse symptoms?
**How to Answer:**
- That's the exact contrast of our two-layer idempotency design:
  - **Same `Idempotency-Key` + identical payload** (accidental double-tap / retry): Redis replays the existing incident (`200/201`, `X-Idempotent-Replay: true`).
  - **Same `Idempotency-Key` + different payload** (e.g., symptoms escalated): the SHA-256 payload fingerprint check catches the mutation and returns **`409 Conflict`**, so clients generate a new `Idempotency-Key` (or update the active incident) rather than silently mutating or duplicating the original SOS.

---

## Section 4: Quick Numbers & Backend Cheat Sheet

- **Ranking Weights:** `0.40` Distance + `0.35` Skills (`+0.20` verified bonus, cap `1.20`) + `0.25` Trust
- **Severity Fan-Out:** L1=`2`, L2=`3`, L3=`5`, L4=`8`, L5=`15`
- **GPS Freshness:** `< 900s` (15 min) | **Urban Tortuosity Factor:** `1.35` | **Auto-Arrival:** `<= 35 m`
- **Nearest Facilities in Snapshot:** AED `<= 10 km`, Hospital `<= 15 km`
- **Escalation Max Radius:** `5,000 m` (`5 km`) | **Idempotency Cache TTL:** `24 hours`
- **Smoke Test Command:** `python scripts/device_smoke.py --base-url http://127.0.0.1:8000`
