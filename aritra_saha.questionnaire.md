# Presentation & Viva Questionnaire — Aritra Saha

**Role:** Project Lead & AI/ML Lead  
**Slides Covered (`NearHelp_AI_Final_Year-2.pptx.pdf`):**
- **Slide 1:** Title & Team Introduction
- **Slide 2:** Project Lead — *The problem and our plan*
- **Slide 3:** Market Analysis — *How NearHelp fits alongside existing services*
- **Slide 11:** AI/ML Lead — *AI guard rules*
- **Slide 14:** Research / Proposed Kolkata Pilot — *Can a nearby alert change who gets help?* (overall project evaluation & pilot framing)
- **Slide 15:** All Members — *Questions and live demonstration*

**Key Files to Know:**
- `ai_service/app/main.py`, `ai_service/app/classifiers/crisis_types.py`, `embedding_service.py`, `emergency_classifier.py`, `severity_predictor.py`
- `ai_service/app/agent/gemini_agent.py`, `knowledge.py`, `guardrails.py`, `state.py`
- `backend/app/services/ai_client.py`
- `android/app/src/main/java/com/example/nearhelp/data/repository/AiAgentRepository.kt`

---

## Section 1: Core Presentation Questions (Directly from Your Slides)

### Q1. What problem does NearHelp AI solve that `112 India / ERSS` and `PulsePoint Respond` do not? (Slides 2–3)
**Model Answer:**
- **112 India / ERSS** routes distress requests to a state emergency control room and dispatches ambulances from stations that may be kilometers away in heavy traffic. While its mobile app can notify nearby registered volunteers, it is tied to state dispatch workflows rather than an open, skill-and-trust-ranked community task flow.
- **PulsePoint Respond** is specialized for suspected cardiac arrest and AED mapping.
- **NearHelp AI** turns a single Android or zero-login Web SOS into an **accepted, trackable task** for nearby helpers across **15 emergency types** (8 clinical + 7 non-medical), ranking helpers by **distance (40%), verified skills (35%), and trust score (25%)**, while providing clinically guardrailed first-aid instructions in **English, Bengali, and Hindi** during the critical minutes before an ambulance arrives.

### Q2. In Slide 2, you separate "Built" from "Planned (Pilot readiness)". Why did you include planned features on Slide 2?
**Model Answer:**
- To be transparent about engineering scope versus production readiness.
- **Built today:** Native Android SOS, zero-login guest web SOS (`/sos`), PostGIS nearby helper matching, FCM push alerts, WebSocket live tracking, Admin panel (`/admin`), and multilingual first-aid guidance.
- **Planned for pilot readiness:** Continuous background GPS (Android foreground service), multi-server WebSocket tracking (Redis Pub/Sub subscriber), automated escalation timers (30s/45s/60s without manual trigger), and true offline SMS relay for zero-connectivity zones.

### Q3. Explain the 62% vs 48% statistic on Slide 14. Did NearHelp AI achieve those numbers?
**Model Answer:**
- **No — and we explicitly state that on the slide.** Those numbers come from a peer-reviewed randomized controlled trial in Stockholm by **Ringh et al. (*New England Journal of Medicine*, 2015, `doi:10.1056/NEJMoa1406038`)**, where dispatching mobile-alerted trained volunteers increased bystander CPR before professional arrival from **48% (control)** to **62% (intervention)**.
- We cite it as clinical motivation for why hyperlocal volunteer dispatch matters. **NearHelp's own impact in Kolkata remains unmeasured** — which is why Slide 14 proposes supervised SOS drills measuring time-to-first-acceptance, time-to-helper-arrival, and unaccepted-request rate by area and time of day.

### Q4. How does the AI classify urgency and handle text, voice, and image inputs? (Slide 11)
**Model Answer:**
- The AI microservice (`ai_service/`, port `8001`) accepts **text**, **voice (`audio_base64`)**, and **scene images (`image_base64`)** and classifies the incident across **15 emergency profiles** (`8` clinical: cardiac arrest, severe bleeding, respiratory/asthma, unconscious/seizure, stroke, severe burns, fracture/trauma, anaphylaxis; `7` non-medical: structural fire, electrical fire, LPG gas leak, road accident, drowning, physical assault, urban flood/collapse).
- **Severity scoring (`0–100` mapped to Levels `1–5`)** evaluates four dimensions based on AHA ACLS/ATLS and Manchester Triage principles:
  1. **Life Threat (LT)**
  2. **Time Sensitivity (TS)**
  3. **Casualty Risk (CR)**
  4. **Environmental Hazard (EH)**
- Score `>= 80` maps to **Level 5 (Critical)**, widening initial search radius to `3–5 km` and flagging `auto_call=True` (`108`/`112`).

### Q5. What are the "AI guard rules" on Slide 11, and how do you stop the LLM from hallucinating dangerous medical advice?
**Model Answer:**
- We use a **5-node LangGraph `StateGraph`** (`triage_node` -> `protocol_retriever_node` -> `safety_guardrail_node` -> `handover_node` OR `reasoning_and_response_node`) backed by `HallucinationGuardrails`:
  1. **Grounded Retrieval:** Instead of open-ended generation, `protocol_retriever_node` fetches one of **8 curated clinical protocols** (`GROUNDED_PROTOCOLS` in `knowledge.py`) citing AHA, IRC, WHO, GINA, ILAE, ASA, BBA, ATLS/NDMA, and Section 134A of the Motor Vehicles Act (Good Samaritan protection), plus `110 BPM` CPR pacing.
  2. **Pre-LLM Inspection & Contraindications:** Before any LLM call, `HallucinationGuardrails.inspect_query()` checks regex blocks (e.g., field tracheotomy, removing impaled objects, setting bones, sucking snake venom, aspirin in stroke, inducing vomiting for corrosives) and `evaluate_contraindications()` evaluates **6 contraindication rules** (`NO_ORAL_FLUIDS_UNCONSCIOUS`, `NO_MOVING_SPINAL_TRAUMA`, `NO_OBJECTS_IN_SEIZURE_MOUTH`, `NO_ICE_OR_PASTE_ON_BURNS`, `DO_NOT_STOP_CPR_FOR_RIBS`, `NO_REMOVING_IMPALED_OBJECT`).
  3. **Post-LLM Sanitization:** `sanitize_llm_response()` scans the generated reply for unsafe instructions without negation (`not`, `never`, `avoid`, `prohibit`) and prepends a `CRITICAL SAFETY NOTICE` if triggered.

---

## Section 2: Technical Deep-Dive Questions

### Q6. Why did you remove ChromaDB / Vector RAG and replace it with `knowledge.py`?
**Model Answer:**
- Earlier planning specs proposed ChromaDB RAG, which introduced vector-DB indexing overhead, cold-start latency, and retrieval variance in an emergency path where seconds matter.
- In commit `9699a81`, we replaced ChromaDB with **curated, deterministic protocol dictionaries (`GROUNDED_PROTOCOLS`)** in `ai_service/app/agent/knowledge.py`. Every emergency type maps directly to verified, cited steps with zero vector-DB runtime dependencies.

### Q7. How does classification work when `GEMINI_API_KEY` is missing or Gemini is offline?
**Model Answer:**
- `EmbeddingService` falls back to **`ClinicalSemanticVectorizer`**, a deterministic **384-dimensional** feature-hashing vectorizer (`sha256` for unigrams + `md5` for bigrams) weighted by `CLINICAL_LEXICON` containing **English, Bengali, and transliterated Hindi** terms.
- Similarity is computed using cosine similarity with a composite score of `0.60 * max_sim + 0.25 * top_3_avg + 0.15 * centroid_sim`, boosted by symptom-token and reference-word overlap.
- Similarly, `SeverityPredictor` falls back to `_predict_clinical_rules()` across 9 deterministic priority branches, using weighted formulas (`0.55*LT + 0.35*TS + 0.05*CR + 0.05*EH` when `LT >= 85` or `TS >= 85`, else `0.45*LT + 0.30*TS + 0.15*CR + 0.10*EH`).

### Q8. Explain the 3-tier AI outage fallback chain shown on Slide 11.
**Model Answer:**
1. **Tier 1 — `ai_service` (`:8001`):** Full LangGraph agent + Gemini + `ClinicalSemanticVectorizer` + `HallucinationGuardrails`.
2. **Tier 2 — Backend `AIClient` (`backend/app/services/ai_client.py`):** If `ai_service` times out (`10s`) or is unreachable, the backend runs `_local_fallback_triage`, `_local_fallback_severity`, and `_local_fallback_agent_chat` (covering 27 conditions).
3. **Tier 3 — Android `AiAgentRepository.kt`:** If the phone has no network or backend access, Android executes its own local **27-condition clinical rule engine** on-device so basic first-aid instructions remain available offline.

### Q9. As Project Lead, how did you divide work and ensure integration across 6 team members?
**Model Answer:**
- We aligned ownership along clear module boundaries: Architecture & Docker topology (Adil), Android + Web SPAs (Dishari), FastAPI SOS/PostGIS/WebSockets (Plaban), PostgreSQL/PostGIS schema & Kolkata seed data (Sayantan), Security/Encryption/Testing (Avisikta), and Project coordination + AI/ML Service (myself).
- Integration was enforced through shared REST/WebSocket contracts (`schemas/`), Docker Compose for local multi-service runs, and an end-to-end two-client smoke script (`backend/scripts/device_smoke.py`).

---

## Section 3: Tough Examiner / Audit Questions (Be Ready for These!)

### Q10. *Hard Question:* Your repo has a known bug where `SOSService` passes `crisis_type` and `symptoms` to `SeverityRequest`, which expects `emergency_type` and `detected_symptoms`. What happens at runtime?
**How to Answer:**
- Acknowledge it honestly: in `backend/app/services/sos_service.py`, `SeverityRequest` is instantiated with `crisis_type`, `symptoms`, and `photo_url`, whereas `backend/app/schemas/ai.py` defines `emergency_type` and `detected_symptoms`. Pydantic ignores extra fields, so `text` still triggers classification/severity scoring, while `crisis_type`/`symptoms` are silently dropped. Aligning those field names is a straightforward 1-file fix in `sos_service.py`.

### Q11. *Hard Question:* If a user puts a personal Gemini API key on Android, `AiAgentRepository.kt` calls Gemini directly from the phone. Doesn't that bypass all your LangGraph guardrails on Slide 11?
**How to Answer:**
- Yes — we documented that exact finding in `docs/architecture/AI_SYSTEM.md` and `docs/reference/KNOWN_ISSUES.md`. When `tokenStorage.getGeminiApiKey()` is set, Android calls `generativelanguage.googleapis.com` directly before falling back to `/api/v1/ai/agent/chat`. For pilot/production, that direct-to-Gemini client path should be removed so **all** LLM traffic passes through the backend and LangGraph `HallucinationGuardrails`.

### Q12. *Hard Question:* Is `handover_node` using real patient data, and why do 3 backend AI agent tests fail when `GEMINI_API_KEY` is present in `.env`?
**How to Answer:**
- **Handover demo data:** Currently `handover_node` in `gemini_agent.py` (and `_local_fallback_handover`) uses placeholder patient metadata (`"Rajesh Sengupta"`, age `54`, `O+`, `cpr_compressions_estimated=330`) for prototype demonstration; wiring it to the live user's decrypted Medical ID and `timeline_events` is part of pilot hardening.
- **3 failing tests with `GEMINI_API_KEY` set:** In `AIClient._local_fallback_agent_chat`, when `ai_service` (`:8001`) isn't running, the backend calls Gemini *before* running deterministic contraindication and CPR-depth rules. Running with `GEMINI_API_KEY=""` passes `100/100` backend tests, and the real fix is moving deterministic guardrail checks *ahead* of the fallback LLM call (just like `ai_service` already does).

### Q13. *Hard Question:* Why do `gemini_agent.py` and `vision_service.py` import `google.genai`, while `severity_predictor.py` and `speech_service.py` import legacy `google.generativeai`? And why do `backend` (`gemini-3.5-flash-lite`) and `ai_service` (`gemini-2.0-flash`) list different default model names?
**How to Answer:**
- Different AI modules were built/upgraded iteratively, leaving both the newer `google-genai` SDK and legacy `google-generativeai` SDK in `ai_service`, and causing config drift between `backend/app/core/config.py` and `ai_service/app/core/config.py`. Consolidating onto `google-genai` and a single shared model setting is an easy cleanup item.

### Q14. *Hard Question:* What happens if Gemini returns no response, or if an audio/image input is sent without a Gemini API key?
**How to Answer:**
- For text chat, it falls back deterministically to `GROUNDED_PROTOCOLS` (or the 27-condition rule engine).
- For audio/image when `GEMINI_API_KEY` is unset, `SpeechService` and `VisionService` currently return mock prototype strings unless UTF-8 test hints are passed — meaning real multimodal audio/image analysis in production requires a valid `GEMINI_API_KEY` (or a local Whisper/vision model if offline multimodality is needed).

---

## Section 4: Quick Numbers & Live Demo Cheat Sheet

- **Emergency Profiles:** `15` (`8` clinical + `7` non-medical)
- **Grounded Protocols (`knowledge.py`):** `8` (with AHA/IRC/WHO/GINA/ILAE/ASA/BBA/ATLS citations + Sec 134A MV Act)
- **Contraindication Rules:** `6` | **Local Fallback Rule Conditions:** `27` (Backend & Android)
- **Local Embedding Vector Size:** `384` dims (`ClinicalSemanticVectorizer`, EN/BN/HI lexicon)
- **CPR Pacing Constant:** `110 BPM` | **Severity Levels:** `1–5` (`0–100` score)
- **Stockholm Trial Citation:** Ringh et al., *NEJM* 2015 (`62%` vs `48%` bystander CPR)
- **AI Tests:** `57` tests in `ai_service/tests/` (needs `ai_service` venv with `langgraph`)
