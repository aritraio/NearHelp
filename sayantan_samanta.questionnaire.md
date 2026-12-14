# Presentation & Viva Questionnaire — Sayantan Samanta

**Role:** Database Lead  
**Slides Covered (`NearHelp_AI_Final_Year-2.pptx.pdf`):**
- **Slide 12:** Database, Security & QA Lead — *Security and testing* (7 tables, 3 spatial indexes, Kolkata dataset)
- **Slide 13:** Database, Security & QA Lead — *What must change before a pilot?* (SQLite vs PostGIS & persistence readiness)
- **Slide 15:** All Members — *Questions and live demonstration*

**Key Files to Know:**
- `backend/app/db/session.py` (`init_db()`, async engine & connection pool)
- `backend/app/models/` (`user.py`, `user_presence.py`, `sos_event.py`, `response.py`, `timeline_event.py`, `skill_verification.py`, `facility.py`)
- `data/regional/kolkata_facilities.json` (plus police, fire, blood bank catalogs)
- `docs/architecture/DATABASE.md`, `docs/architecture/diagrams/04-database-erd.md`

---

## Section 1: Core Presentation Questions (Directly from Your Slides)

### Q1. Name the 7 tables and 3 spatial indexes in your database schema (Slide 12).
**Model Answer:**
Our PostgreSQL 16 + PostGIS 3.4 database has **7 core tables**:
1. **`users`** — Auth credentials, trust score (`50.0` default), badges, `skills` JSON, `emergency_contacts` JSON (max 5), encrypted medical fields, `device_info` JSON, and PostGIS `location`.
2. **`user_presence`** — 1-to-1 with `users` (`user_id` PK/FK, `last_seen_at`), upserted with a 30-second throttle to compute the Admin panel's 5-minute "Online Now" metric across workers.
3. **`sos_events`** — Incident type, severity (`1–5`, `0–100`), escalation state, `ai_triage_data`, `metadata_info` (idempotency fingerprint), coordinates, and `status`.
4. **`responses`** — Many-to-one link between `users` and `sos_events` tracking `ACCEPTED`, `EN_ROUTE`, `ARRIVED`, `DECLINED`, `CANCELLED`, initial distance/ETA, ranking score, and feedback.
5. **`timeline_events`** — Immutable chronological audit log + persisted participant chat (`actor_id`, `event_type`, `details` JSON, `timestamp`).
6. **`skill_verifications`** — Certificate upload workflow (`PENDING` / `APPROVED` / `REJECTED`, `certificate_url`, `reviewed_by`, `rejection_reason`).
7. **`facilities`** — Hospitals, trauma centers, blood banks, clinics, and public AED stations with capacity flags and AED cabinet access codes.

**3 GiST Spatial Indexes (all on `Geometry(POINT, 4326)`):**
1. `idx_users_location` on `users(location)`
2. `idx_sos_events_location` on `sos_events(location)`
3. `idx_facilities_location` on `facilities(location)`

### Q2. Why did you unify incident milestones and chat messages inside `timeline_events` instead of having a separate `messages` table?
**Model Answer:**
- Earlier planning specs proposed a separate `messages` table, which forced clients and audit queries to join and merge two separate timelines (`sos_events` state changes vs chat messages).
- By storing chat as `event_type = "chat_message"` with `{text, language}` in `timeline_events.details`, every incident has **one single, ordered, immutable audit trail** covering creation, AI classification, responder acceptance, radius expansion, arrival, chat, and resolution.

### Q3. Tell us about the Kolkata dataset on Slide 12. How is it loaded?
**Model Answer:**
- On startup, `FacilityService` seeds **`data/regional/kolkata_facilities.json`** into the `facilities` table: **18 major Kolkata hospitals** (including AMRI Salt Lake, Apollo, Fortis, Medica, SSKM, CNMCH, Barasat) and **6 public AED stations** (Godrej Waterside Towers 1 & 2, Technopolis, DLF 1, Sector V Metro, EcoSpace) complete with building names, location descriptions, and cabinet access codes.
- `data/regional/` also includes regional catalogs for Kolkata police stations, fire stations, and blood banks.

### Q4. Why does Slide 13 warn: "SQLite unit tests cannot exercise PostGIS distance searches"?
**Model Answer:**
- For fast CI/local unit testing, `backend/tests/conftest.py` uses in-memory SQLite (`sqlite+aiosqlite:///:memory:`), compiles `Geometry` columns to `BLOB`, and stubs `ST_DWithin` to always return `1` and `ST_Distance` to return `0`.
- That means unit tests verify API logic and transactions, **not** actual PostGIS spatial radius filtering—which is why running `backend/scripts/device_smoke.py` against real PostgreSQL + PostGIS is mandatory before every release.

### Q5. How are medical fields stored in `users`? Are all health columns encrypted?
**Model Answer:**
- **Encrypted at rest (AES-256-GCM ciphertext strings prefixed with `aes256gcm:`):** `medical_conditions`, `known_allergies`, and `medical_notes`.
- **Stored in plaintext for fast triage/querying or display:** `blood_group`, `has_pacemaker`, `is_organ_donor`, and `emergency_contacts`.

---

## Section 2: Technical Deep-Dive Questions

### Q6. How do you configure SQLAlchemy's async connection pool for PostgreSQL?
**Model Answer:**
In `backend/app/db/session.py`, we use `sqlalchemy.ext.asyncio` + `asyncpg` with `AsyncAdaptedQueuePool`:
- `pool_size=10`, `max_overflow=20`, `pool_timeout=30s`, `pool_recycle=1800s`, `pool_pre_ping=True`.
- `statement_cache_size=0` and `prepared_statement_cache_size=0` for compatibility with managed Postgres poolers (like PgBouncer / Render Postgres).
- Startup also normalizes `postgres://` and `postgresql://` URLs to `postgresql+asyncpg://`.

### Q7. How do anonymous SOS events affect foreign keys in `sos_events`?
**Model Answer:**
- `sos_events.broadcaster_id` is a nullable UUID foreign key to `users.id` with `ON DELETE SET NULL`.
- When a disposable guest account is used, `broadcaster_id` links to that guest user; if `is_anonymous=True` is passed or a user is later deleted by an admin, `broadcaster_id` is `NULL` (preserving the incident record and `timeline_events` audit log without breaking referential integrity).

### Q8. How are user skills stored across both `users` and `skill_verifications`?
**Model Answer:**
- `skill_verifications` acts as the **workflow & audit table** (`PENDING`, `APPROVED`, `REJECTED`, `certificate_url`, `reviewed_by`, `reviewed_at`).
- When an admin approves a verification, `SkillService` also denormalizes the approved entry into `users.skills` (JSON array) and awards badges in `users.badges` + `+5.0` `trust_score`, allowing `RankingService` to score responders in one query without joining `skill_verifications` on every SOS dispatch.

---

## Section 3: Tough Examiner / Audit Questions (Be Ready for These!)

### Q9. *Hard Question:* `alembic` is listed in `backend/requirements.txt`, yet there are no Alembic migrations in the repository. How do schema changes work right now?
**How to Answer:**
- Honest answer from our database audit (`docs/architecture/DATABASE.md`): we haven't initialized an Alembic `migrations/` directory yet. Currently `init_db()` in `backend/app/db/session.py` calls `Base.metadata.create_all` and runs idempotent `ALTER TABLE ... ADD COLUMN IF NOT EXISTS` and `CREATE INDEX IF NOT EXISTS` statements for PostgreSQL. Before production, initializing proper Alembic versioned migrations is required so column type changes or constraints can be rolled back safely.

### Q10. *Hard Question:* Look at `sos_events.location` (`idx_sos_events_location`) and `users.location` (`idx_users_location`). Are there any bugs with how those Geometry columns are written or queried?
**How to Answer:**
- Yes — we identified **two concrete database issues** during our architecture audit:
  1. **Unpopulated `sos_events.location`:** `SOSService.create_sos_event` saves `latitude` and `longitude` floats, but does not construct a `WKTElement` for `sos_events.location`, leaving that Geometry column `NULL` on new rows.
  2. **Index vs. Cast Mismatch:** `idx_users_location` is a `GIST (location)` index on `Geometry(POINT, 4326)`, while `GeoService` filters on `location::geography`. Adding a functional geography GiST index (`GIST ((location::geography))`) and populating `sos_events.location` on insert fixes both.

### Q11. *Hard Question:* Does `FacilityService.get_nearby_facilities` use PostGIS `ST_DWithin` and `idx_facilities_location`?
**How to Answer:**
- Currently `FacilityService.get_nearby_facilities` filters facilities in Python using Haversine rather than executing a PostGIS `ST_DWithin` query—acceptable when the seeded Kolkata table has ~24 rows, but switching it to PostGIS `ST_DWithin` will be necessary once national/multi-city facility datasets are imported.

### Q12. *Hard Question:* Why is `backend/nearhelp.db` sitting in the repository working tree, and why does `users.device_info` store JSON instead of normalized columns?
**How to Answer:**
- `backend/nearhelp.db` is a local SQLite dev artifact (gitignored in `.gitignore`, not part of Postgres production).
- Storing dynamic telemetry (`available`, `location_updated_at`, `last_heading`, `last_speed`, `platform`) in `users.device_info` JSON avoided frequent schema migrations during rapid prototyping; for high-frequency tracking at scale, moving live availability/telemetry into a dedicated indexed table or Redis geospatial hash (`GEOADD`) would reduce PostgreSQL row churn.

### Q13. *Hard Question:* What happens when an admin deletes a user who has past SOS events, responses, or skill verifications?
**How to Answer:**
- Foreign keys use explicit referential actions: `responses.responder_id` and `skill_verifications.user_id` use `ON DELETE CASCADE`, while `sos_events.broadcaster_id`, `timeline_events.actor_id`, and `skill_verifications.reviewed_by` use `ON DELETE SET NULL` so historical emergency audit logs are preserved.

---

## Section 4: Quick Numbers & Schema Cheat Sheet

- **DB Engine:** PostgreSQL `16` + PostGIS `3.4` (`asyncpg` driver)
- **Pool Settings:** `pool_size=10`, `max_overflow=20`, `pool_recycle=1800s`
- **Tables:** `7` (`users`, `user_presence`, `sos_events`, `responses`, `timeline_events`, `skill_verifications`, `facilities`)
- **Spatial Indexes:** `3` GiST indexes (`idx_users_location`, `idx_sos_events_location`, `idx_facilities_location`, SRID `4326`)
- **Seeded Kolkata Data:** `24` facilities (`18` hospitals + `6` public AED stations in Sector V / Newtown)
- **Presence Window:** `30s` write throttle | `300s` (`5 min`) "Online Now" window
