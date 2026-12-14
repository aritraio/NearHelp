# Presentation & Viva Questionnaire — Avisikta Saha

**Role:** Security & QA Lead  
**Slides Covered (`NearHelp_AI_Final_Year-2.pptx.pdf`):**
- **Slide 12:** Database, Security & QA Lead — *Security and testing*
- **Slide 13:** Database, Security & QA Lead — *What must change before a pilot?*
- **Slide 15:** All Members — *Questions and live demonstration*

**Key Files to Know:**
- `backend/app/core/crypto.py`, `security.py`, `dependencies.py`, `middleware.py`, `config.py`
- `backend/app/main.py` (CSP headers, `/uploads`, exception handler)
- `android/app/src/main/java/com/example/nearhelp/data/local/TokenStorage.kt`, `data/api/RetrofitClient.kt`
- `backend/tests/`, `ai_service/tests/`, `android/app/src/test/`, `backend/scripts/device_smoke.py`
- `docs/reference/SECURITY.md`, `TESTING.md`, `KNOWN_ISSUES.md`

---

## Section 1: Core Presentation Questions (Directly from Your Slides)

### Q1. How is sensitive medical data protected at rest and on mobile devices? (Slide 12)
**Model Answer:**
- **Server-side at rest (`backend/app/core/crypto.py`):** `medical_conditions`, `known_allergies`, and `medical_notes` are encrypted using **AES-256-GCM** (`AESGCM`) with a fresh **12-byte random nonce** per encryption, stored as `aes256gcm:` payloads.
- **Android local storage (`TokenStorage.kt`):** Session tokens and pending SOS keys are stored in **`EncryptedSharedPreferences`** backed by Android KeyStore (`MasterKey.AES256_GCM`, `AES256_SIV` key encryption, `AES256_GCM` value encryption).
- **Network logging:** `RetrofitClient.kt` enforces `HttpLoggingInterceptor.Level.NONE` so JWTs and medical payloads are never printed to Logcat.

### Q2. Explain your authentication, access control, and web security controls on Slide 12.
**Model Answer:**
- **Password Hashing:** `bcrypt` with per-password random salt (`bcrypt.gensalt()`), handling bcrypt's 72 UTF-8 byte boundary.
- **JWT Sessions:** HS256 JWTs (`python-jose`) with explicit `type` (`access` `15m`, `refresh` `7d`, `guest` `60m`) and `jti` UUID claims. `get_current_user` re-queries the DB and blocks suspended accounts (`is_active=False`).
- **Rate Limiting:** Sliding-window limiter capping `/auth/` `POST` routes at **30 requests per 60 seconds per IP**.
- **Admin RBAC:** `/api/v1/admin/*` requires `is_superuser=True`, and admins cannot suspend, demote, or delete themselves (`409 Conflict` self-lockout guard).
- **Web Hardening (`/sos` & `/admin`):** Strict Content Security Policy (`default-src 'self'; script-src 'self'; frame-ancestors 'none'`), `Cache-Control: no-store`, `X-Content-Type-Options: nosniff`, `Referrer-Policy: no-referrer`, and **in-memory-only** admin tokens (never `localStorage`).

### Q3. Break down the 255 automated tests reported on Slide 12. What does each suite cover?
**Model Answer:**
- **Backend (`100` tests across `13` files in `backend/tests/`):** `pytest` + `pytest-asyncio` + `httpx` + `aiosqlite` covering Auth (`17`), Tracking WS (`12`), SOS Engine (`9`), Skill Verification (`9`), Admin (`8`), Facilities (`8`), AI Agent (`7`), Crypto (`6`), Profile/Medical (`6`), Routing (`6`), Device Workflow (`5`), AI Classify (`4`), AI Severity (`3`).
- **AI Service (`57` tests across `5` files in `ai_service/tests/`):** Classifier (`20`), Severity (`15`), LangGraph Agent (`10`), Agent WS (`6`), Guardrails (`6`).
- **Android Unit (`98` tests across `17` files in `android/app/src/test/`):** JUnit 4 + Robolectric + MockWebServer covering ViewModels (`Incident`, `Auth`, `Assistant`, `Map`, `Profile`, `Tracking`, `Navigation`), Repositories, WebSocket client, i18n, and Theme.
- **Two-Client Integration Smoke (`backend/scripts/device_smoke.py`):** Exercises the full two-client HTTP + WebSocket SOS flow against real PostgreSQL + PostGIS.

### Q4. Walk through the four "What must change before a pilot?" items on Slide 13.
**Model Answer:**
1. **Save the SOS first:** `SOSService.create_sos_event` currently awaits AI severity scoring (`<= 10s` timeout) before saving/notifying. We must persist and dispatch immediately, then score asynchronously in the background.
2. **Share tracking updates:** `ws_manager` and `_live_telemetry_cache` are in-memory on one Uvicorn worker; we need a Redis Pub/Sub subscriber loop so multiple server workers share live incident state.
3. **Harden access:** Remove development auth shortcuts (dev Firebase mock tokens, unverified phone OTP stub, default admin auto-bootstrap), authenticate `/uploads` and read/AI/escalation routes before accepting public users or certificates.
4. **Test real map queries:** SQLite unit tests stub `ST_DWithin -> 1`; we must gate every release on `device_smoke.py` running against real PostGIS.

---

## Section 2: Technical Deep-Dive Questions

### Q5. Why is `GEMINI_API_KEY=""` required when running the 100 backend tests (`AGENTS.md`)?
**Model Answer:**
- When `ai_service` (`:8001`) is not running during backend unit tests and `backend/.env` has a `GEMINI_API_KEY`, `AIClient._local_fallback_agent_chat` calls live Gemini **before** running deterministic contraindication and CPR-depth checks.
- That caused `3` tests in `test_ai_agent.py` to fail (`97 passed, 3 failed`) because live LLM prose didn't match exact expected strings (`"5 to 6 cm"`, `"110"`) or emit `ContraindicationAlert` objects. Setting `GEMINI_API_KEY=""` exercises the deterministic fallback path (`100/100` pass), and fixing the execution order permanently resolves the bug.

### Q6. How do you protect incident WebSocket mutations (`/ws/tracking/{id}`)?
**Model Answer:**
- While read/subscribe connections are permitted for incident tracking, mutating actions over WebSocket (`chat_message`, `action_log`) verify the sender's JWT and restrict actions strictly to the incident's `victim`, assigned `responder`, or `admin`.

### Q7. How do you verify encryption without breaking tests or legacy rows?
**Model Answer:**
- `backend/tests/test_crypto.py` (`6` test cases) verifies AES-256-GCM round-trip encryption/decryption, unique 12-byte random nonces (same plaintext produces different ciphertexts), and safe fallback behavior.

---

## Section 3: Tough Examiner / Audit Questions (Be Ready for These!)

### Q8. *Hard Question:* Your audit says `crypto.py` derives the AES-256-GCM key directly from `SHA-256(SECRET_KEY)`. What happens if you need to rotate your JWT `SECRET_KEY` after a security incident?
**How to Answer:**
- Great security question — that is a verified design flaw documented in `docs/reference/SECURITY.md`. Coupling JWT signing (`SECRET_KEY`) and medical record encryption (`SHA-256(SECRET_KEY)`) means rotating `SECRET_KEY` to invalidate compromised JWTs simultaneously breaks decryption of all existing `medical_conditions`, `known_allergies`, and `medical_notes`. Before pilot launch, we must split them into independent `JWT_SECRET_KEY` and `MEDICAL_DATA_ENCRYPTION_KEY` (KMS/versioned key ID) secrets.

### Q9. *Hard Question:* Are there any dev authentication bypasses or hardcoded secrets still in the repository right now?
**How to Answer:**
Yes — our Security Audit (`docs/reference/SECURITY.md`) explicitly documented them so they get fixed before pilot:
1. **Dev Firebase bypass (`firebase_service.py`):** When `ENVIRONMENT` is `development`/`test`/`testing`, `/api/v1/auth/google` accepts `mock_*` prefixes, raw emails, and unverified JWT claims.
2. **Phone OTP stub (`auth_service.py`):** `/phone/verify` accepts any `otp_code` of length `>= 4` when `id_token` is omitted.
3. **Default admin auto-bootstrap (`config.py` + `session.py`):** `init_db()` auto-creates/promotes `INITIAL_ADMIN_EMAIL` (`admin@nearhelp.ai`) with a default password if not cleared.
4. **Committed Maps key (`strings.xml`):** `google_maps_key` is committed in XML and must be moved to `local.properties` / CI secrets and restricted.

### Q10. *Hard Question:* If a volunteer uploads a medical certificate PDF, can someone else download it?
**How to Answer:**
- Currently yes, if they have or guess the `/uploads/certificates/...` URL, because `backend/app/main.py` mounts `/uploads` via `StaticFiles` without authentication. That is why Slide 13 explicitly says *"restrict uploads before accepting public users or certificates"* — replacing public static serving with signed, admin/owner-authorized download endpoints (or private S3/R2 pre-signed URLs).

### Q11. *Hard Question:* Does GitHub Actions CI actually run your 255 tests on every push?
**How to Answer:**
- Honest answer (`docs/reference/TESTING.md`): right now `.github/workflows/ci.yml` only runs `ruff check .` and `docker compose config` — it does **not** execute `pytest` or Gradle `./gradlew :app:testDebugUnitTest`. Wiring `GEMINI_API_KEY="" pytest`, `ai_service` `pytest`, and Gradle unit tests into GitHub Actions is an immediate QA priority.

### Q12. *Hard Question:* What happens on Android if `EncryptedSharedPreferences` / Android KeyStore throws an exception on an older or buggy device? And can a logged-out JWT still be used?
**How to Answer:**
- **KeyStore fallback:** `TokenStorage.kt` currently falls back silently to unencrypted `SharedPreferences` (`nearhelp_prefs_fallback`) if KeyStore initialization fails. In production, we should surface an explicit security error or re-initialize keys rather than silently downgrading to plaintext.
- **Logout revocation:** Logout currently clears tokens client-side only; because there is no Redis JWT `jti` blocklist yet, an intercepted access token stays valid up to `15` minutes (or `7` days for refresh) unless `is_active` is disabled in DB. Adding a Redis `jti` revocation list on logout solves this cleanly.

### Q13. *Hard Question:* Notice `CORS_ORIGINS` has `"*"` with `allow_credentials=True`, and `global_exception_handler` returns `str(exc)` in HTTP 500s. Why is that risky?
**How to Answer:**
- Wildcard CORS with credentials is overly permissive for browser-based attacks (though browsers block `*` + credentials on standard fetches, origin allowlists must be explicit), and returning raw `str(exc)` in 500 responses can leak internal SQL/file paths. Both must be tightened to explicit allowed origins and generic error messages with server-side correlation IDs before pilot deployment.

---

## Section 4: Quick Numbers & Security/QA Cheat Sheet

- **Total Automated Tests:** `255` (`100` Backend + `57` AI Service + `98` Android) + `device_smoke.py`
- **Encryption:** `AES-256-GCM` (`12-byte` nonce) + Android `EncryptedSharedPreferences` (`MasterKey.AES256_GCM`)
- **Password Hash:** `bcrypt` (72 UTF-8 byte cap) | **Rate Limit:** `30 POST/min/IP` on `/auth/`
- **JWT Lifetimes:** `15 min` access | `7 days` refresh | `60 min` guest
- **Verification Commands:**
  - `cd backend && ruff check . && GEMINI_API_KEY="" .venv/bin/pytest -q`
  - `cd ai_service && ruff check . && pytest -q`
  - `cd android && ./gradlew :app:testDebugUnitTest :app:assembleDebug :app:lintDebug`
  - `cd backend && python scripts/device_smoke.py --base-url http://127.0.0.1:8000`
