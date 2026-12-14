# Presentation & Viva Questionnaire — Dishari Samanta

**Role:** Mobile & Web UI Lead  
**Slides Covered (`NearHelp_AI_Final_Year-2.pptx.pdf`):**
- **Slide 7:** Mobile & Web UI Lead — *Sending an SOS on Android*
- **Slide 8:** Mobile & Web UI Lead — *Support beyond the SOS button*
- **Slide 9:** Mobile & Web UI Lead — *Web SOS and the admin panel*
- **Slide 15:** All Members — *Questions and live demonstration*

**Key Files to Know:**
- `android/app/src/main/java/com/example/nearhelp/NearHelpApplication.kt`
- `android/app/src/main/java/com/example/nearhelp/ui/` (`auth/`, `home/`, `incident/`, `assistant/`, `map/`, `guardian/`, `profile/`, `components/`, `design/`)
- `android/app/src/main/java/com/example/nearhelp/data/repository/` (`UserRepository.kt`, `AiAgentRepository.kt`, etc.)
- `android/localization/ui-translations.tsv`, `android/tools/generate_ui_strings.py`
- `backend/app/sos_web/` (`index.html`, `app.js`, `style.css`), `backend/app/admin_web/` (`index.html`, `app.js`, `style.css`)

---

## Section 1: Core Presentation Questions (Directly from Your Slides)

### Q1. Why does the Android SOS button require a 2-second hold followed by a 5-second symptom prompt? (Slide 7)
**Model Answer:**
- **2-second press-and-hold (`CareSosHoldButton`):** Prevents panic or pocket-dial false alarms while remaining faster and simpler than filling out a form.
- **5-second countdown prompt (`MedicalEmergencyDialog`):** Lets a calm bystander or conscious caller tap quick symptom chips (*Chest pain, Bleeding, Seizure*) for better AI triage and skill matching—**but if the victim cannot tap or type, the countdown auto-dispatches the SOS when the 5 seconds expire** so help is never blocked by UI input.

### Q2. Why do you offer "Get emergency help" as a guest without forcing sign-in? (Slide 7)
**Model Answer:**
- In a life-threatening emergency, forcing email/OTP registration costs critical seconds or excludes someone borrowing a bystander's phone. Guest bypass creates an immediate session so the caller can share GPS and connect to nearby responders right away, while Google Sign-In and email accounts remain available for registered responders and persistent medical profiles.

### Q3. Explain the four Android modules beyond the SOS button on Slide 8.
**Model Answer:**
1. **Crisis Assistant:** Interactive AI first-aid chat with protocol citations, contraindication warning banners, and an emergency handover summary.
2. **Nearby Medical Map:** Google Maps Compose + **Places SDK (New)** displaying nearby hospitals and pharmacies within a **3 km** radius.
3. **Guardian Radar:** One-tap `ACTION_SENDTO` SMS alert containing a Google Maps GPS link sent to the user's saved emergency contacts (up to 5).
4. **Profile & Skills:** Manages an encrypted Medical ID (conditions, allergies, medical notes, blood group, pacemaker/organ-donor flags), emergency contacts, UI language, and PDF/image training certificate uploads for admin verification.

### Q4. Why did you build a separate Guest Web SOS (`/sos`) in addition to the Android app? (Slide 9)
**Model Answer:**
- A victim or bystander might not have the NearHelp Android APK installed (or may be on iOS/laptop). Opening `/sos` in any mobile or desktop browser gives instant access to GPS locking, manual landmark editing, the 2-second hold SOS, 5-second prompt, live responder tracking on the map, and quick `108` / `112` calling—with zero app download or login.

### Q5. What can operators do inside the Admin Command Center (`/admin`)? (Slide 9)
**Model Answer:**
- Protected by superuser login (`is_superuser=True`), `/admin` provides:
  1. **Overview & Users:** Live community KPIs (Total users, **Online Now** within a 5-minute window, Enabled accounts, Pending reviews, Active emergencies) with 10-second auto-refresh, user search/filtering, status/role moderation, and a **"Clean demo logins"** cleanup action.
  2. **Skill Verifications:** Queue of responder-uploaded certificates (`/uploads/certificates/...`) where admins inspect credentials and **Approve** (granting `+5.0` trust score, verified badge, and FCM push) or **Reject** with a reason.
  - Note: When disconnected or unauthenticated in preview mode, the dashboard gracefully indicates an offline preview state rather than crashing.

---

## Section 2: Technical Deep-Dive Questions

### Q6. How is navigation and ViewModel scoping handled in the Android app?
**Model Answer:**
- We use **Jetpack Navigation 3** (`NavDisplay` with `rememberViewModelStoreNavEntryDecorator`) and manual dependency wiring in `NearHelpApplication.kt` + `viewModel { ... }` factories (no Hilt).
- All SOS creation, incident browsing, live GPS tracking, and participant chat share `IncidentScreen` and `IncidentViewModel`, scoped per navigation entry so each incident keeps isolated state with no hardcoded demo data.

### Q7. How does the Android app handle poor network connectivity when triggering an SOS?
**Model Answer:**
- First, a **fresh GPS gate (`< 120s`)** ensures we don't dispatch stale coordinates.
- Second, before/during network dispatch, the app persists `pending_sos_key` (the UUID `Idempotency-Key`) and the SOS payload inside **`EncryptedSharedPreferences`**. If connectivity drops mid-request, the UI surfaces **"Resume pending SOS"** so retrying uses the exact same `Idempotency-Key` and never creates duplicate alerts.

### Q8. How did you implement multilingual support across the UI?
**Model Answer:**
- Rather than manually editing multiple Android `strings.xml` files (which causes missing keys and drift), we maintain a single source of truth in `android/localization/ui-translations.tsv` and run `python3 android/tools/generate_ui_strings.py` to generate **English, Bengali (`values-bn`), and Hindi (`values-hi`)** `ui_strings.xml` resources—alongside 31 selectable profile language codes.

### Q9. How are the `/sos` and `/admin` web apps secured on the frontend?
**Model Answer:**
- Both are Vanilla HTML/CSS/JS served same-origin by FastAPI (`backend/app/sos_web/` and `backend/app/admin_web/`), avoiding third-party CDN script risks.
- The server enforces strict **Content Security Policy (`default-src 'self'; script-src 'self'; frame-ancestors 'none'`)**, `Cache-Control: no-store`, and `X-Content-Type-Options: nosniff`.
- Crucially, the admin JWT is kept **in JavaScript memory only**—never written to `localStorage` or `sessionStorage`—protecting it from persistent XSS theft.

---

## Section 3: Tough Examiner / Audit Questions (Be Ready for These!)

### Q10. *Hard Question:* How does responder location updating work on Android when the app is minimized or the screen is off?
**How to Answer:**
- Honest answer: currently, when a user toggles **"Available to help nearby"**, Android sends a **15-second GPS heartbeat** while active, and incoming alerts trigger a **4-second `EmergencyAlertOverlay`** via FCM. However, a persistent **Android Foreground Service for continuous background GPS** is still in our *Planned / Pilot Readiness* roadmap (Slide 2), meaning OS background restrictions can pause updates if the app is killed or backgrounded for long periods.

### Q11. *Hard Question:* Look at `UserRepository.kt` vs `IncidentRepository` in your Android codebase. What happens if a user opens their Profile after their 15-minute access token expires?
**How to Answer:**
- Good catch—our codebase audit documented that `AndroidIncidentRepository` and `ProfileViewModel.submitQualification` use `SessionTokens.bearer()` (which automatically refreshes expired 15-minute access tokens using the 7-day refresh token), whereas `UserRepository.kt` reads `tokenStorage.getAccessToken()` directly. Updating `UserRepository.kt` to use `SessionTokens.bearer()` fixes that inconsistency.

### Q12. *Hard Question:* Why does Guardian Radar use `ACTION_SENDTO` (opening the user's SMS app) instead of silently sending SMS in the background?
**How to Answer:**
- Two practical reasons: (1) Google Play heavily restricts `SEND_SMS` permissions for non-default SMS apps, and (2) `ACTION_SENDTO` (`smsto:`) requires zero dangerous SMS permissions while letting the user immediately verify recipients and hit send with their pre-filled GPS link even if mobile data is weak. (True automated offline SMS SOS relay without user tap is listed under future pilot readiness.)

### Q13. *Hard Question:* On `/sos` (Web SOS), if a guest submits an anonymous SOS (`is_anonymous=true`), can they later resolve or cancel it?
**How to Answer:**
- Our audit found an important edge case: on the backend, setting `is_anonymous=True` sets `broadcaster_id = None`, which causes `resolve_sos` and `cancel_sos` owner checks to return `403 Forbidden` for that caller (only an admin can close it). On Android, `SosCreateRequest` omits `is_anonymous` for guest sessions (keeping a disposable guest `user_id` as `broadcaster_id`) so mobile guests *can* close their own SOS; aligning Web `/sos` to always bind a disposable guest token fixes that gap.

### Q14. *Hard Question:* Why is there an `allowBackup="true"` and `usesCleartextTraffic="true"` flag in `AndroidManifest.xml`?
**How to Answer:**
- `usesCleartextTraffic="true"` was enabled during local HTTP LAN testing (`10.0.2.2:8000` / local Wi-Fi IP) against FastAPI without TLS. For production/Play Store release, both `usesCleartextTraffic` and `allowBackup` must be set to `false` so all traffic uses HTTPS/WSS (`Render` or TLS reverse proxy) and local app data isn't backed up unencrypted.

---

## Section 4: Quick Numbers & UI Demo Cheat Sheet

- **SOS Gesture Timing:** `2s` Hold -> `5s` Medical Prompt -> Auto-dispatch
- **Fresh GPS Gate:** `< 120s` | **Responder Heartbeat:** `15s` | **Alert Overlay:** `4s`
- **Nearby Medical Map Radius:** `3 km` (Google Places SDK New `6.0.2`)
- **Emergency Contacts Cap:** `5` | **UI Languages:** `3` (`EN`, `BN`, `HI` via `ui-translations.tsv`) + `31` profile codes
- **Android Unit Tests:** `98` tests across `17` files (`JUnit 4 + Robolectric + MockWebServer`)
- **Web Routes to Demo:** `/sos` (test in Chrome mobile view `390x844`) & `/admin`
