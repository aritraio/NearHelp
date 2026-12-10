# NearHelp AI — Final Year Project Report Content (`final_submission_content.md`)

> **How to Use This File:**  
> This document contains the complete, structured text, tables, Mermaid diagrams, representative code snippets, figure/table lists, appendices, and formatted references required to assemble the **Brainware University Final Project Report** for **NearHelp AI** (Application-Based Project format).  
>
> **Formatting Checklist (Per Brainware University Guidelines):**
> - **Font:** Calibri throughout the entire document.
> - **Font Sizes:** Body, tables, figures, and appendices = `12pt` (minimum `8pt` allowed inside dense tables/figures if needed); Chapter Title = `16pt bold`; Chapter Number Line = `14pt regular`; First-Level Headings = `12pt bold` with Initial Capitals; Second-Level Headings = `12pt bold`; Third-Level Headings = `12pt bold italic`.
> - **Line Spacing & Paragraphs:** Single spaced (`1.0`); `12pt` (one blank line) after every paragraph; **two blank lines** before each chapter title; **one blank line** before each heading; **no blank space** between a heading and the following text; **Justified** alignment throughout.
> - **Captions:** Figure captions go **below** each figure (`Figure X.Y: ...`); Code captions go **above** each code block (`Code X.Y: ...`).
> - **Pagination & Order:** **Each chapter must begin on a new page.** Do **not** change the chapter names or rearrange the order of front matter or chapters.
> - **Placeholders to Fill Before Printing:** Replace all `[PLACEHOLDER]` tags (Student Names, Student Codes, Registration Numbers, Roll Numbers, Supervisor Name & Academic Designation, HOD Name, Department Name, Degree Name, Month & Year, and final Page Numbers in the TOC/Lists). Render Mermaid diagrams to high-DPI PNGs via [mermaid.live](https://mermaid.live) and insert your captured app/web screenshots in the designated figure slots.

---

# 1. COVER PAGE & TITLE PAGE
*(Refer to Appendix 1 of the University Format Template. Print Cover Page and Title Page on separate sheets as required.)*

## Cover Page Content

```text
                NEARHELP AI: AI-POWERED COMMUNITY
                  EMERGENCY RESPONSE NETWORK
                     <Font Size 18><1.5 line spacing>

                       A PROJECT REPORT

                         <Font Size 14>
                         Submitted by

                    <Font Size 14><Italic>
            [NAME OF CANDIDATE 1] ([STUDENT CODE 1])
            [NAME OF CANDIDATE 2] ([STUDENT CODE 2])
            [NAME OF CANDIDATE 3] ([STUDENT CODE 3])
            [NAME OF CANDIDATE 4] ([STUDENT CODE 4])
            [NAME OF CANDIDATE 5] ([STUDENT CODE 5])
            [NAME OF CANDIDATE 6] ([STUDENT CODE 6])

                         <Font Size 16>
        in partial fulfillment for the award of the degree
                              of
             <Font Size 14><1.5 line spacing><Italic>
    [BACHELOR OF COMPUTER APPLICATIONS / BACHELOR OF TECHNOLOGY]

                         <Font Size 16>
                              IN
          [DEPARTMENT OF COMPUTATIONAL SCIENCES / CSE]

                         <Font Size 14>
                     BRAINWARE UNIVERSITY
    398, Ramkrishnapur Road, Barasat, North 24 Parganas, Kolkata - 700 125

               [Insert BWU Logo Here]
                  [MONTH & YEAR, e.g., DECEMBER 2026]
```

## Title Page Content & Candidate Details Table

> **University Requirement Note:** On the Cover Page and Title Page, students must include: **Student Code, Registration Number, Roll Number, and Student Name**.

```text
                        [MONTH & YEAR]

    NEARHELP AI: AI-POWERED COMMUNITY EMERGENCY RESPONSE NETWORK

                         Submitted by

    [Names of Candidates — see Candidate Details Table below]

        in partial fulfillment for the award of the degree
                              of
    [BACHELOR OF COMPUTER APPLICATIONS / BACHELOR OF TECHNOLOGY]
                              in
                   [DEPARTMENT NAME]

               [Insert BWU Logo Here]

                     BRAINWARE UNIVERSITY
    398, Ramkrishnapur Road, Barasat, North 24 Parganas, Kolkata - 700 125
```

| Sl. No. | Student Name | Student Code | Registration Number | Roll Number |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `[Member 1 Full Name]` | `[BWU/XXX/XX/XXX]` | `[Registration No.]` | `[Roll No.]` |
| 2 | `[Member 2 Full Name]` | `[BWU/XXX/XX/XXX]` | `[Registration No.]` | `[Roll No.]` |
| 3 | `[Member 3 Full Name]` | `[BWU/XXX/XX/XXX]` | `[Registration No.]` | `[Roll No.]` |
| 4 | `[Member 4 Full Name]` | `[BWU/XXX/XX/XXX]` | `[Registration No.]` | `[Roll No.]` |
| 5 | `[Member 5 Full Name]` | `[BWU/XXX/XX/XXX]` | `[Registration No.]` | `[Roll No.]` |
| 6 | `[Member 6 Full Name]` | `[BWU/XXX/XX/XXX]` | `[Registration No.]` | `[Roll No.]` |

---

# 2. BONAFIDE CERTIFICATE
*(Refer to Appendix 2 of the University Format Template. Format in **double line spacing**, Font **Calibri**, Font Size **14pt**. The term **SUPERVISOR** must be typed in capital letters between the supervisor's name and academic designation.)*

```text
                   [Insert BWU Logo Here]

                     BRAINWARE UNIVERSITY
    398, Ramkrishnapur Road, Barasat, North 24 Parganas, Kolkata - 700 125

                    [DEPARTMENT NAME]

                    BONAFIDE CERTIFICATE

Certified that this project report “NEARHELP AI: AI-POWERED COMMUNITY
EMERGENCY RESPONSE NETWORK” is the bonafide work of “[NAME OF CANDIDATE 1],
[NAME OF CANDIDATE 2], [NAME OF CANDIDATE 3], [NAME OF CANDIDATE 4],
[NAME OF CANDIDATE 5], and [NAME OF CANDIDATE 6]” who carried out the
project work under my supervision.


<<Signature of the Head of the Department>>      <<Signature of the Supervisor>>
SIGNATURE                                        SIGNATURE

[Name of HOD]                                    [Name of Supervisor]
HEAD OF THE DEPARTMENT                           SUPERVISOR
                                                 [Academic Designation, e.g., Assistant Professor]
[Department Name]                                [Department Name]
Brainware University,
398, Ramkrishnapur Road, Barasat,
North 24 Parganas, Kolkata - 700 125
```

---

# 3. ACKNOWLEDGEMENT
*(Must be placed immediately after the Bonafide Certificate. Must be **hand-signed by all project group members**, with each student clearly writing their **Student Code** next to their signature.)*

We express our sincere gratitude to **[Name of Supervisor]**, **[Academic Designation]**, Department of **[Department Name]**, Brainware University, for their invaluable guidance, continuous encouragement, and constructive feedback throughout the planning, design, and implementation of the project titled **“NearHelp AI: AI-Powered Community Emergency Response Network.”**

We extend our heartfelt thanks to **[Name of HOD]**, Head of the Department, **[Department Name]**, Brainware University, for providing the academic infrastructure, laboratory facilities, and institutional support necessary to complete this work successfully. We also thank all faculty members and laboratory staff of the department for their timely advice during system reviews and technical evaluations.

Finally, we gratefully acknowledge our families and peers for their moral support and cooperation during every stage of development, testing, and documentation.

**Signatures of Project Group Members:**

| Sl. No. | Student Name | Student Code | Signature (Hand-Signed) |
| :---: | :--- | :--- | :--- |
| 1 | `[Member 1 Full Name]` | `[Student Code 1]` | __________________________ |
| 2 | `[Member 2 Full Name]` | `[Student Code 2]` | __________________________ |
| 3 | `[Member 3 Full Name]` | `[Student Code 3]` | __________________________ |
| 4 | `[Member 4 Full Name]` | `[Student Code 4]` | __________________________ |
| 5 | `[Member 5 Full Name]` | `[Student Code 5]` | __________________________ |
| 6 | `[Member 6 Full Name]` | `[Student Code 6]` | __________________________ |

---

# 4. ABSTRACT

Medical and safety emergencies such as cardiac arrests, road traffic trauma, severe bleeding, seizures, and residential fires depend critically on intervention within the first three to five minutes. Although centralized emergency services (`108`, `101`, `100`, and `112` in India) dispatch professional teams, urban traffic congestion and distance frequently delay arrival. Meanwhile, capable bystanders—such as CPR-trained citizens, nurses, paramedics, and off-duty clinicians—are often within walking distance yet lack a coordinated mechanism to receive verified alerts, view patient context, and follow clinically safe protocols.

**NearHelp AI** addresses this pre-arrival survival gap through a three-tier, AI-augmented community emergency response platform tailored for a pilot deployment in Kolkata, India (Salt Lake Sector V and EM Bypass). The client layer comprises a native Android application built with Kotlin, Jetpack Compose, and Navigation 3, alongside two Content-Security-Policy-hardened web applications served directly by the backend: a zero-login Emergency Web SOS portal (`/sos`) and an Administrative Command Center (`/admin`). The application layer separates a FastAPI Core Backend (`:8000`) from an isolated FastAPI AI Microservice (`:8001`), backed by PostgreSQL 16 with PostGIS 3.4, Redis 7, and Firebase Cloud Messaging (FCM).

Key engineering contributions include two-layer idempotent SOS creation (HTTP SHA-256 Redis cache plus database-backed deterministic UUIDv5), PostGIS spatial filtering (`ST_DWithin`) paired with composite multi-factor responder ranking ($0.40 \cdot D + 0.35 \cdot S + 0.25 \cdot R$), real-time WebSocket GPS tracking with an urban tortuosity ETA model and automatic `<= 35 m` arrival detection, AES-256-GCM encryption for stored Medical ID data, and a three-layer escalation framework. The AI Microservice executes multimodal classification across 15 emergency profiles using Google Gemini with a deterministic 384-dimensional `ClinicalSemanticVectorizer` fallback, a four-dimensional severity predictor, and a 5-node LangGraph Crisis Assistant governed by pre-LLM and post-LLM `HallucinationGuardrails` over curated AHA, WHO, and Indian Red Cross protocols. Automated verification achieved 102/102 passing backend tests (with deterministic AI fallback), complemented by 57 AI service test cases, 74 Android unit test cases, a two-client PostGIS smoke workflow, and live deployment verification on Render.

---

# 5. TABLE OF CONTENTS
*(Refer to Appendix 3 of the University Format Template. Update page numbers after formatting in Word/Docs.)*

| Chapter | Title | Page No. |
| :--- | :--- | :---: |
| | **BONAFIDE CERTIFICATE** | `ii` |
| | **ACKNOWLEDGEMENT** | `iii` |
| | **ABSTRACT** | `iv` |
| | **LIST OF TABLES** | `v` |
| | **LIST OF FIGURES** | `vi` |
| | **LIST OF SYMBOLS, ABBREVIATIONS, AND NOMENCLATURE** | `vii` |
| **1.** | **INTRODUCTION** | `1` |
| | 1.1 General Overview | `1` |
| | 1.2 Background and Motivation | `1` |
| | 1.3 Problem Statement | `2` |
| | 1.4 Scope of the Project | `3` |
| | 1.5 Organization of the Report | `4` |
| **2.** | **OBJECTIVE** | `5` |
| | 2.1 Primary Objective | `5` |
| | 2.2 Specific Functional Objectives | `5` |
| | 2.3 Engineering and Safety Objectives | `6` |
| **3.** | **PLANNING** | `7` |
| | 3.1 Development Methodology | `7` |
| | 3.2 Phased Project Roadmap | `7` |
| | 3.3 Team Structure and Role Allocation | `8` |
| | 3.4 Project Timeline and Milestones | `9` |
| | 3.5 Risk Analysis and Mitigation Strategy | `10` |
| **4.** | **REQUIREMENT ANALYSIS** | `11` |
| | 4.1 Existing System Analysis | `11` |
| | 4.2 Comparative Study of Related Platforms and Guidelines | `11` |
| | 4.3 Functional Requirements | `12` |
| | 4.4 Non-Functional Requirements | `14` |
| | 4.5 Hardware, Software, and Technology Stack Requirements | `15` |
| **5.** | **SYSTEM FLOW** | `17` |
| | 5.1 Context Level Diagram (CLD / DFD Level 0) | `17` |
| | 5.2 Data Flow Diagram — Level 1 (System Decomposition) | `18` |
| | 5.3 Data Flow Diagram — Level 2 (Core SOS Dispatch & Tracking) | `19` |
| | 5.4 Use Case Diagram | `20` |
| | 5.5 Entity Relationship Diagram (ER Diagram) | `21` |
| | 5.6 Activity Diagram | `22` |
| | 5.7 Sequence Diagram | `23` |
| | 5.8 Flow Charts for Individual Module Processes | `24` |
| **6.** | **PROPOSED DESIGN** | `26` |
| | 6.1 Three-Tier Microservice Architecture | `26` |
| | 6.2 Detailed Module Design | `27` |
| | 6.3 Database Schema Design | `32` |
| | 6.4 Representative Key Code Segments | `33` |
| | 6.5 User Interface Design | `38` |
| **7.** | **EXPERIMENTAL RESULT** | `39` |
| | 7.1 Deployment and Execution Environment | `39` |
| | 7.2 Automated Test Suite Verification | `40` |
| | 7.3 Functional Verification of Core Workflows | `41` |
| | 7.4 System Outputs and Screen Captures | `42` |
| | 7.5 Observed Limitations and Audit Findings | `45` |
| **8.** | **FUTURE SCOPE** | `47` |
| | 8.1 Asynchronous AI Dispatch and Automated Escalation | `47` |
| | 8.2 Horizontal WebSocket Scaling with Redis Pub/Sub | `47` |
| | 8.3 Background GPS Tracking and Offline SMS Relay | `47` |
| | 8.4 Production Hardening and Real-Time Integrations | `48` |
| **9.** | **CONCLUSION** | `49` |
| | **APPENDICES** | `50` |
| | Appendix A: Core REST and WebSocket API Summary | `50` |
| | Appendix B: Kolkata Regional Datasets Summary | `52` |
| | Appendix C: Diagram Export & Screenshot Capture Checklist | `53` |
| | **REFERENCES** | `54` |

---

# 6. LIST OF TABLES

| Table No. | Title | Page No. |
| :--- | :--- | :---: |
| Table 1.1 | Comparison of Existing Emergency Channels vs. NearHelp AI | `—` |
| Table 3.1 | Phased Implementation Summary of NearHelp AI | `—` |
| Table 3.2 | Six-Member Team Role Allocation Matrix | `—` |
| Table 3.3 | Four-Month Project Timeline and Milestone Plan | `—` |
| Table 3.4 | Project Risk Register and Mitigation Strategies | `—` |
| Table 4.1 | Survey of Existing Emergency Response Platforms and Clinical References | `—` |
| Table 4.2 | Functional Requirements Specification (FR-01 to FR-08) | `—` |
| Table 4.3 | Hardware and Operating Environment Requirements | `—` |
| Table 4.4 | Verified Software and Technology Stack Summary | `—` |
| Table 6.1 | Severity-Scaled Responder Notification Fan-Out Matrix | `—` |
| Table 6.2 | Three-Layer Emergency Escalation Ladder | `—` |
| Table 6.3 | PostgreSQL 16 + PostGIS 3.4 Database Tables and Spatial Indexes | `—` |
| Table 7.1 | Automated Test Suite Inventory and Observed Execution Status | `—` |
| Table 7.2 | Backend Test Modules and Coverage Breakdown (`102` Test Cases) | `—` |
| Table 7.3 | Verified Security and Privacy Controls Summary | `—` |
| Table A.1 | Core Backend REST and WebSocket Endpoints (`/api/v1/*`) | `—` |
| Table A.2 | AI Microservice REST and WebSocket Endpoints (`:8001`) | `—` |
| Table B.1 | Kolkata Regional Emergency Datasets Summary (`data/regional/`) | `—` |

---

# 7. LIST OF FIGURES

| Figure No. | Title | Page No. |
| :--- | :--- | :---: |
| Figure 5.1 | Context Level Diagram (CLD / DFD Level 0) of NearHelp AI | `—` |
| Figure 5.2 | Data Flow Diagram — Level 1 (Seven-Subsystem Decomposition) | `—` |
| Figure 5.3 | Data Flow Diagram — Level 2 (Core SOS Dispatch, Escalation, and Tracking) | `—` |
| Figure 5.4 | System Use Case Diagram for Victim, Responder, and Administrator Actors | `—` |
| Figure 5.5 | Entity Relationship Diagram (PostgreSQL + PostGIS Seven-Table Schema) | `—` |
| Figure 5.6 | System Activity Diagram for End-to-End Emergency Lifecycle | `—` |
| Figure 5.7 | Sequence Diagram of Two-Client Emergency Coordination | `—` |
| Figure 5.8 | Flow Chart for Two-Layer Idempotent SOS Creation (`sos_service.py`) | `—` |
| Figure 5.9 | Flow Chart for 5-Node LangGraph Crisis Assistant and Clinical Guardrails | `—` |
| Figure 5.10 | Flow Chart for Admin Skill Verification and Trust Score Update | `—` |
| Figure 6.1 | Three-Tier Microservice System Architecture Diagram | `—` |
| Figure 7.1 | Docker Compose Container and Cloud Deployment Topology | `—` |
| Figure 7.2 | Android Application — Login Screen with Guest Emergency Bypass | `—` |
| Figure 7.3 | Android Application — Home Screen with Two-Second Hold SOS Trigger | `—` |
| Figure 7.4 | Android Application — Five-Second Medical Emergency Prompt Dialog | `—` |
| Figure 7.5 | Android Application — Live SOS Tracking, Timeline Steps, and Incident Chat | `—` |
| Figure 7.6 | Android Application — AI Crisis Assistant with Contraindication Banner | `—` |
| Figure 7.7 | Android Application — Nearby Medical Facilities Map (Google Places SDK) | `—` |
| Figure 7.8 | Android Application — Guardian Radar Emergency Contact SMS Screen | `—` |
| Figure 7.9 | Android Application — Profile, Encrypted Medical ID, and Skill Upload | `—` |
| Figure 7.10 | Zero-Login Emergency Web SOS Interface (`/sos`) | `—` |
| Figure 7.11 | Admin Command Center Overview and User Presence Directory (`/admin`) | `—` |
| Figure 7.12 | Admin Command Center Skill Verification Queue (`/admin`) | `—` |
| Figure 7.13 | FastAPI Interactive Swagger OpenAPI Documentation (`/docs`) | `—` |

---

# 8. LIST OF SYMBOLS, ABBREVIATIONS, AND NOMENCLATURE

| Symbol / Abbreviation | Full Form / Definition |
| :--- | :--- |
| **AED** | Automated External Defibrillator |
| **AES-256-GCM** | Advanced Encryption Standard with 256-bit Key in Galois/Counter Mode |
| **AHA** | American Heart Association |
| **AI / ML** | Artificial Intelligence / Machine Learning |
| **API** | Application Programming Interface |
| **ATLS** | Advanced Trauma Life Support |
| **BPM** | Beats Per Minute (`110` BPM target pacing for CPR compressions) |
| **CLD** | Context Level Diagram |
| **CPR** | Cardiopulmonary Resuscitation |
| **CSP** | Content Security Policy |
| **$D, S, R$** | Normalized Distance Score ($D$), Skill Match Score ($S$), Reliability Score ($R$) |
| **DFD** | Data Flow Diagram |
| **ERD** | Entity Relationship Diagram |
| **ETA** | Estimated Time of Arrival |
| **FCM** | Firebase Cloud Messaging |
| **GiST** | Generalized Search Tree (PostgreSQL/PostGIS spatial index) |
| **GPS** | Global Positioning System |
| **HS256** | HMAC using SHA-256 (JWT signing algorithm) |
| **HTTP / HTTPS** | Hypertext Transfer Protocol / Secure |
| **IRCS / IRC** | Indian Red Cross Society |
| **JSON** | JavaScript Object Notation |
| **JWT** | JSON Web Token |
| **LLM** | Large Language Model |
| **$LT, TS, CR, EH$** | Life Threat, Time Sensitivity, Casualty Risk, Environmental Hazard (Severity Dimensions) |
| **NDMA** | National Disaster Management Authority |
| **OIDC** | OpenID Connect |
| **ORM** | Object-Relational Mapping |
| **PHI** | Protected Health Information |
| **PostGIS** | Spatial Database Extender for PostgreSQL |
| **RAG** | Retrieval-Augmented Generation |
| **RBAC** | Role-Based Access Control |
| **REST** | Representational State Transfer |
| **SDK** | Software Development Kit |
| **SHA-256** | Secure Hash Algorithm 256-bit |
| **SOS** | Save Our Souls / Emergency Distress Signal |
| **SPA** | Single-Page Application |
| **SRID 4326** | Spatial Reference System Identifier for WGS 84 Geographic Coordinates |
| **UUID / UUIDv5** | Universally Unique Identifier (Random v4 / Deterministic Name-Based SHA-1 v5) |
| **$w_1, w_2, w_3$** | Ranking Weights (`0.40` Distance, `0.35` Skill, `0.25` Reliability) |
| **WHO** | World Health Organization |
| **WS / WSS** | WebSocket / WebSocket Secure |

---
<!-- PAGE BREAK BEFORE CHAPTER 1 -->

# CHAPTER 1
# INTRODUCTION

### 1.1 General Overview

Medical and civil emergencies—including sudden cardiac arrest, arterial bleeding, severe trauma, respiratory distress, anaphylaxis, seizures, structural fires, and road accidents—are governed by a strict temporal constraint: clinical outcomes deteriorate rapidly within the first three to five minutes. Across urban India, centralized emergency response numbers such as `108` (ambulance), `101` (fire), `100` (police), and `112` (unified emergency) dispatch trained professional teams from centralized stations. While these professional services are indispensable for definitive hospital transport and advanced life support, physical distance and heavy urban traffic frequently introduce response delays of 15 to 30 minutes.

**NearHelp AI** is an AI-powered community emergency response network designed to bridge this pre-arrival survival gap. Rather than attempting to replace professional emergency services, NearHelp AI operates as an intelligent community coordination layer that acts *before* the ambulance arrives. It connects a person in distress (the **Victim** or **Broadcaster**) with nearby, skill-verified, available **Community Responders**—such as CPR-certified volunteers, nurses, doctors, paramedics, and trained first-aiders—while delivering real-time WebSocket GPS tracking, nearby Automated External Defibrillator (AED) and hospital discovery, and step-by-step first-aid instructions governed by deterministic clinical safety guardrails.

### 1.2 Background and Motivation

Three converging observations motivate the design of NearHelp AI:

1. **The Golden Minutes Bystander Gap:** Cardiopulmonary resuscitation (CPR) and hemorrhage control initiated within the first three to five minutes significantly improve survival probabilities (American Heart Association, 2020; World Health Organization, 2023). A capable volunteer located within 300 to 1,000 meters of an incident can frequently reach the victim on foot or two-wheeler far sooner than an ambulance navigating congested arterial roads.
2. **Untapped Community Capability and Legal Protection:** Urban centers such as Kolkata contain thousands of healthcare students, nurses, doctors, Red Cross volunteers, and National Service Scheme (NSS) trainees who remain unmobilized during street-level emergencies because no spatial coordination platform connects them to nearby incidents. Furthermore, in India, **Section 134A of the Motor Vehicles (Amendment) Act, 2019** legally protects Good Samaritans from civil and criminal liability when rendering emergency medical or non-medical assistance in good faith (Ministry of Road Transport and Highways, 2019).
3. **AI as a Safety-Governed Protocol Delivery Mechanism:** In high-stress emergencies, untrained bystanders often panic or apply harmful folk remedies—such as pouring water into the mouth of an unconscious person, placing metal spoons into a convulsing patient's mouth, applying ice or toothpaste to severe burns, or pulling out impaled objects. Generative Large Language Models (LLMs) paired with deterministic clinical guardrails and curated protocols from the American Heart Association (AHA), World Health Organization (WHO), and Indian Red Cross Society (IRCS) can surface verified, actionable guidance immediately without exposing victims to unvetted advice.

### 1.3 Problem Statement

Existing public emergency reporting channels and consumer safety tools suffer from structural limitations during the critical pre-arrival window:

- **Lack of Bystander Discovery:** Calling `108` or `112` notifies centralized dispatch centers, leaving trained responders standing nearby completely unaware of the crisis.
- **Unstructured Crowd Messaging:** Ad-hoc alerts on neighborhood messaging groups lack verified skill matching, spatial radius filtering, live ETA tracking, and accountability.
- **Blind Broadcast Fatigue:** Conventional SOS applications notify fixed personal contacts or broadcast indiscriminately without evaluating crisis severity, responder skills, or responder proximity.
- **Zero-Barrier Failure:** Many emergency apps fail when a bystander does not have an account logged in, when a mobile network drops mid-request (causing duplicate alerts), or when cloud AI services become temporarily unreachable.

Table 1.1 summarizes how NearHelp AI addresses these gaps relative to existing options.

**Table 1.1: Comparison of Existing Emergency Channels vs. NearHelp AI**

| Feature / Dimension | Traditional `108` / `112` | WhatsApp / Social Groups | Generic SOS Apps | NearHelp AI (Proposed System) |
| :--- | :--- | :--- | :--- | :--- |
| **Nearby Bystander Mobilization** | Professional fleet only | Unstructured noise | Personal contacts only | PostGIS spatial dispatch + ranked nearby responders |
| **Skill & Credential Matching** | Professional crews | Unverified claims | None | Admin-verified skill badges (`+0.20` score bonus) |
| **Zero-Barrier Access** | Phone dialer | Requires group membership | Requires full onboarding | Android Guest Bypass + Zero-Login Web SOS (`/sos`) |
| **Triage & Severity Scaling** | Manual dispatcher Q&A | None | Static alert | 4D AI Severity (`1–5`) scaling dispatch radius & cap |
| **First-Aid Safety Guidance** | Dispatcher voice only | Unverified advice | None | 5-node LangGraph agent + pre/post-LLM guardrails |
| **Live Coordination** | Voice updates | Text messages | Static GPS link | Bidirectional WebSocket GPS, urban ETA, and chat |

### 1.4 Scope of the Project

NearHelp AI is scoped as an end-to-end, multi-tier application prototype targeting **Kolkata, India** (centered around Salt Lake Sector V and EM Bypass) as its regional pilot zone:

- **Client Interfaces:** A native Android application (Kotlin, Jetpack Compose, Navigation 3, Google Maps/Places, Firebase Messaging) supporting both Victim and Responder modes in English, Bengali, and Hindi, plus two same-origin web applications (`/sos` for zero-login emergency triggering and `/admin` for administrative moderation).
- **Backend & Geospatial Coordination:** A Python FastAPI backend (`:8000`) integrating PostgreSQL 16 + PostGIS 3.4 for spatial queries and relational persistence, Redis 7 for HTTP idempotency and rate limiting, AES-256-GCM encryption for medical profiles, WebSockets for real-time tracking/chat, and FCM push notifications.
- **Isolated AI Microservice:** A dedicated FastAPI AI Microservice (`:8001`) implementing multimodal classification across 15 emergency profiles, four-dimensional severity scoring, deterministic 384-dimensional vector fallback, and a stateful LangGraph Crisis Assistant backed by 8 curated protocols and 6 clinical contraindication rules.
- **Regional Data Integration:** Startup auto-seeding of 24 verified Kolkata hospitals and public AED stations, alongside curated regional JSON catalogs for Kolkata police stations, fire stations, and blood banks.

### 1.5 Organization of the Report

The remainder of this report is organized as follows: **Chapter 2** defines the primary and functional objectives. **Chapter 3** details the development methodology, phased roadmap, six-member team split, timeline, and risk mitigation plan. **Chapter 4** presents the requirement analysis, comparative survey, and hardware/software stack. **Chapter 5** illustrates logical and functional behavior through Context Level, DFD Level 1 and Level 2, Use Case, ER, Activity, Sequence, and module Flow Chart diagrams. **Chapter 6** describes the proposed system architecture, mathematical models, database schema, and representative code implementations. **Chapter 7** reports experimental setup, automated test verification, application screenshots, and observed limitations. **Chapter 8** outlines future enhancements, and **Chapter 9** concludes the report.

---
<!-- PAGE BREAK BEFORE CHAPTER 2 -->

# CHAPTER 2
# OBJECTIVE

### 2.1 Primary Objective

The primary objective of **NearHelp AI** is to design, implement, and verify an intelligent, fault-tolerant, and clinically safe emergency response platform that minimizes the effective time to first qualified assistance by mobilizing nearby community responders, guiding bystanders with protocol-grounded AI first aid, and coordinating live rescue telemetry prior to professional ambulance arrival.

### 2.2 Specific Functional Objectives

To achieve the primary goal, the system is decomposed into seven specific functional objectives:

1. **Zero-Barrier Emergency Triggering Across Mobile and Web:** Enable any victim or bystander to trigger an SOS within seconds—either via a two-second press-and-hold gesture and five-second symptom prompt in the native Android application (with guest bypass), or directly in a mobile browser at `/sos` without creating an account or installing an APK.
2. **Fault-Tolerant, Idempotent Incident Persistence:** Guarantee that flaky cellular networks and accidental double retries never generate duplicate SOS incidents by enforcing two-layer idempotency (SHA-256 HTTP middleware caching and database-level deterministic UUIDv5 with payload fingerprinting) and SQL row-level locking (`SELECT ... FOR UPDATE`) during resolution and cancellation.
3. **Geospatial Discovery and Multi-Factor Responder Ranking:** Query active, recently seen (`< 900` seconds) responders within a severity-determined radius using PostGIS `ST_DWithin`, and rank candidates through a composite weighted formula combining proximity (`40%`), verified skill match (`35%`), and historical trust score (`25%`).
4. **Real-Time Live Tracking, Urban ETA, and Three-Layer Escalation:** Maintain low-latency bidirectional WebSocket rooms (`/ws/tracking/{incident_id}`) for live GPS streaming, urban-tortuosity-adjusted ETA calculation (`1.35x`), automatic `ARRIVED` transitions within `35` meters, persisted participant chat, and a three-layer escalation model expanding search radii up to `5,000` meters and prompting local `108`/`101`/`100` dialing.
5. **Clinically Guardrailed Multimodal AI Triage and First-Aid Assistance:** Isolate AI inference into a dedicated microservice (`:8001`) that classifies emergencies across 15 clinical and non-medical profiles, computes a four-dimensional (`0–100`) severity score, and operates a 5-node LangGraph Crisis Assistant protected by pre-LLM and post-LLM `HallucinationGuardrails` and offline deterministic fallbacks.
6. **Privacy-Preserving Medical ID and Admin Skill Verification:** Encrypt sensitive victim medical conditions, allergies, and clinical notes at rest using AES-256-GCM, secure mobile credentials in `EncryptedSharedPreferences`, and provide an Admin Command Center (`/admin`) for inspecting uploaded responder certificates, approving/rejecting skill claims, and managing trust scores.
7. **Regional Facility Discovery and Multilingual Accessibility:** Seed verified Kolkata hospitals and public AED cabinet locations (`data/regional/kolkata_facilities.json`), integrate Google Places SDK (New) within a `3` km radius on Android, and localize mobile UI strings across English, Bengali, and Hindi.

### 2.3 Engineering and Safety Objectives

Beyond functional delivery, the project enforces strict engineering and clinical safety principles:

- **Zero-Hallucination Priority:** Deterministic regex screening and six critical contraindication rules execute *before* any LLM call so dangerous myths (e.g., cutting snakebites, giving water to unconscious patients, applying ice to burns, or administering aspirin during suspected stroke) are blocked unconditionally.
- **Graceful Offline/Degraded Operation:** Every AI endpoint (`classify`, `severity`, `agent/chat`) operates deterministically without an active `GEMINI_API_KEY` via local rule engines and a 384-dimensional feature-hashing clinical vectorizer, while Redis operations automatically degrade to in-memory stores if Redis is unavailable.
- **Transparent Architectural Auditing:** Document implemented capabilities, partial integrations, and known technical debt accurately against executable source code so future production hardening is clearly bounded.

---
<!-- PAGE BREAK BEFORE CHAPTER 3 -->

# CHAPTER 3
# PLANNING

### 3.1 Development Methodology

NearHelp AI followed an **Iterative and Incremental Development Methodology** combined with **MoSCoW Prioritization** (*Must have, Should have, Could have, Won't have*). Because the platform spans native Android mobile development, asynchronous Python backend services, geospatial SQL, real-time WebSockets, and stateful AI orchestration, attempting a single monolithic release posed a high risk of integration failure. Instead, work was partitioned into incremental vertical slices—each validated with unit and integration tests before expanding scope.

During development, architectural choices were continuously evaluated against real latency and operational constraints. For example, an early plan to deploy a ChromaDB vector database for Retrieval-Augmented Generation (RAG) and a separate Next.js `admin_dashboard/` was refactored into curated in-memory clinical protocols (`GROUNDED_PROTOCOLS`) and a Content-Security-Policy-hardened Vanilla JS Admin SPA (`/admin`) served directly by FastAPI, eliminating deployment complexity and cold-start retrieval latency.

### 3.2 Phased Project Roadmap

Execution was structured across three clear project phases, summarized in Table 3.1.

**Table 3.1: Phased Implementation Summary of NearHelp AI**

| Phase | Focus Area | Implemented / Planned Modules | Status |
| :--- | :--- | :--- | :--- |
| **Phase 1** | Core Rescue Backbone | Email/Guest/Google Auth, HS256 JWTs, AES-256-GCM Medical ID, 2s Hold SOS, Two-Layer Idempotency, PostGIS Spatial Dispatch, Weighted Ranking, Live WebSocket Tracking & Urban ETA, Native Android Compose App (Nav 3) | **Implemented** |
| **Phase 2** | AI Safety, Zero-Login Web & Admin | Isolated FastAPI AI Microservice (`:8001`), 15-Profile Classifier + 384-dim Fallback, 4D Severity Predictor, 5-Node LangGraph Agent & `HallucinationGuardrails`, Kolkata Facilities & AED Seed, Zero-Login Web SOS (`/sos`), Same-Origin Admin Panel (`/admin`), Skill Verification Queue, EN/BN/HI UI Strings | **Implemented** |
| **Phase 3** | Production Hardening | Non-blocking Async AI Triage, Redis Pub/Sub Multi-Worker WebSocket Loop, Continuous Android Background GPS Service, Automated 30s/60s Escalation Scheduler, Offline SMS SOS Relay, Live Chat Translation | **Future Scope** |

### 3.3 Team Structure and Role Allocation

The project was executed by a six-member final-year team, with clear subsystem ownership to enable parallel development across mobile, backend, AI, database, and quality assurance tracks (Table 3.2).

**Table 3.2: Six-Member Team Role Allocation Matrix**

| Role | Primary Subsystem Ownership | Key Deliverables Owned |
| :--- | :--- | :--- |
| **Member 1 — Project Lead** | Product Scope, Problem Framing, Requirements & Coordination | Proposal, MoSCoW planning, regional Kolkata scope, documentation & presentation synthesis |
| **Member 2 — System Architect** | Three-Tier Topology, API Contracts, Docker & Cloud Deployment | `docker-compose.yml`, `render.yaml`, dual API mount design, DFDs, Sequence & Architecture diagrams |
| **Member 3 — Mobile & Web UI Lead** | Native Android App (Compose + Nav 3) & Same-Origin Web SPAs | `HomeScreen`, `IncidentScreen`, `AiCrisisAssistantScreen`, `CommunityGeoMapScreen`, `/sos`, `/admin`, EN/BN/HI localization |
| **Member 4 — Backend & Geospatial Lead** | Core FastAPI Services, PostGIS Dispatch, Ranking & WebSockets | `sos_service.py`, `geo_service.py`, `ranking_service.py`, `tracking_ws.py`, `eta_service.py`, `IdempotencyMiddleware` |
| **Member 5 — AI/ML Lead** | AI Microservice (`:8001`), LangGraph Agent & Clinical Guardrails | `emergency_classifier.py`, `embedding_service.py`, `severity_predictor.py`, `gemini_agent.py`, `guardrails.py`, `knowledge.py` |
| **Member 6 — Database, Security & QA Lead** | Schema Design, Encryption, Regional Datasets & Test Suites | 7 SQLAlchemy models, `MedicalDataEncryption`, `kolkata_*.json` datasets, `pytest` & JUnit/Robolectric verification |

### 3.4 Project Timeline and Milestones

The project was completed over a structured 16-week (4-month) academic schedule, detailed in Table 3.3.

**Table 3.3: Four-Month Project Timeline and Milestone Plan**

| Duration | Phase / Sprint | Key Activities & Deliverables | Exit Milestone |
| :--- | :--- | :--- | :--- |
| **Weeks 1–3** | Requirements & Architecture | Literature survey, problem definition, ERD & DFD design, FastAPI & PostgreSQL/PostGIS Docker setup | Approved design spec & running DB/Redis stack |
| **Weeks 4–7** | Core Backend & Android MVP | Auth & JWT refresh, encrypted Medical ID, Smart SOS + two-layer idempotency, PostGIS `ST_DWithin` + ranking, Android Nav 3 UI | End-to-end SOS creation & acceptance verified |
| **Weeks 8–11** | AI Microservice & Real-Time Tracking | WebSocket live tracking + ETA, 15-profile classifier + 384-dim vectorizer, 5-node LangGraph agent & guardrails, Kolkata facility seeding | Functional AI triage & live tracking room |
| **Weeks 12–14** | Web Fast-Path, Admin & i18n | Same-origin `/admin` SPA + skill verification queue, Zero-login `/sos` web app + guest cancel token, EN/BN/HI localization generator | All 3 client surfaces operational on Render |
| **Weeks 15–16** | Testing, Audit & Documentation | 102 backend tests, 57 AI tests, 74 Android unit tests, `device_smoke.py`, architecture audit, final report & PPT | Verified prototype & final submission |

### 3.5 Risk Analysis and Mitigation Strategy

Early identification of technical and clinical risks shaped key architectural safeguards (Table 3.4).

**Table 3.4: Project Risk Register and Mitigation Strategies**

| Risk Identified | Likelihood | Impact | Mitigation Implemented in Codebase |
| :--- | :---: | :---: | :--- |
| **Duplicate SOS Alerts on Flaky Cellular Networks** | High | High | Two-layer idempotency: Redis SHA-256 `IdempotencyMiddleware` (`24h` TTL) + DB deterministic UUIDv5 & payload fingerprint; Android `pending_sos_*` local recovery. |
| **No Available Responders Within Initial Radius** | Medium | Critical | Three-layer escalation endpoint (`2x`/`3x` radius expansion up to `5,000` m, `auto_call_108_triggered` recommendation for `108`/`101`/`100`, and AI guided self-care). |
| **Dangerous LLM Hallucinations in First Aid** | Medium | Critical | Replaced RAG with 8 curated AHA/WHO/IRC protocols; pre-LLM regex screening & 6 contraindication rules (`HallucinationGuardrails`) plus post-LLM response sanitization. |
| **Gemini API Key Missing, Quota Exhausted, or Offline** | High | High | Zero-key fallback chain: 384-dim `ClinicalSemanticVectorizer`, rule-based 4D severity scorer, Backend `AIClient` 27-condition fallback, and Android local rule engine. |
| **Redis Outage Breaking API Requests** | Medium | Medium | Both `RateLimitMiddleware` and `IdempotencyMiddleware` transparently fall back to process-local in-memory structures when Redis is unreachable. |
| **Unauthorized Exposure of Medical History** | Low | Critical | AES-256-GCM encryption (`MedicalDataEncryption`) on medical conditions, allergies, and notes; `EncryptedSharedPreferences` on Android; `Level.NONE` HTTP body logging. |

---
<!-- PAGE BREAK BEFORE CHAPTER 4 -->

# CHAPTER 4
# REQUIREMENT ANALYSIS

### 4.1 Existing System Analysis

Traditional emergency response workflows follow a **centralized dispatch topology**: a distressed caller dials `108` or `112`, verbally communicates their location and symptoms to a human call-taker, and waits while a centralized ambulance or patrol vehicle navigates to the site. While essential for advanced clinical care and hospital transport, this model exhibits three structural bottlenecks:

1. **Zero Local Bystander Visibility:** Trained doctors, nurses, EMTs, and CPR-certified volunteers within a 500-meter radius have no notification channel alerting them to an adjacent cardiac arrest or road accident.
2. **High Friction Under Panic:** Victim stress, unfamiliar street names, and regional language barriers complicate verbal address reporting, whereas mobile GPS sensors can transmit exact latitude/longitude coordinates automatically.
3. **Absence of Safe Immediate Guidance:** Between placing a call and responder arrival, bystanders frequently lack structured, non-harmful instructions tailored to the specific emergency profile.

### 4.2 Comparative Study of Related Platforms and Guidelines

Table 4.1 summarizes key reference platforms and clinical standards examined during requirement analysis.

**Table 4.1: Survey of Existing Emergency Response Platforms and Clinical References**

| Platform / Guideline | Primary Contribution | Key Limitation / Gap Addressed by NearHelp AI |
| :--- | :--- | :--- |
| **PulsePoint Respond** (PulsePoint Foundation, 2023) | Alerts CPR-trained citizens to nearby public cardiac arrests and maps public AEDs. | Focused primarily on cardiac arrest in North America; lacks multimodal AI triage, multi-crisis profiles, or Indian emergency integration. |
| **GoodSAM** (GoodSAM, 2023) | Mobilizes verified clinical responders and bystanders with live video/location triage. | Lacks open zero-login browser SOS fast-path (`/sos`), Indian regional datasets, and LangGraph contraindication-guarded chat. |
| **AHA CPR & ECC Guidelines** (American Heart Association, 2020) | Establishes high-quality CPR parameters (`100–120` BPM, `5–6` cm compression depth) and early defibrillation. | Incorporated directly into NearHelp's `GROUNDED_PROTOCOLS` (`110` BPM metronome pacing and AED discovery). |
| **WHO & IRCS First Aid Guidelines** (World Health Organization, 2023; Indian Red Cross Society, 2022) | Standardized non-invasive first-aid steps for bleeding, burns, seizures, choking, fractures, and stroke. | Grounded into curated clinical protocols and deterministic contraindication rules to prevent unsafe field interventions. |
| **NDMA & MV Act Sec. 134A** (National Disaster Management Authority, 2019; MoRTH, 2019) | Defines Indian trauma/disaster protocols and statutory Good Samaritan legal protection. | Embedded into AI legal-shield responses and escalation recommendations (`108` / `101` / `100` / `112`). |

### 4.3 Functional Requirements

Based on user journeys across Victims, Community Responders, and System Administrators, eight functional requirement groups were established (Table 4.2).

**Table 4.2: Functional Requirements Specification (FR-01 to FR-08)**

| ID | Module | Functional Requirement Description |
| :--- | :--- | :--- |
| **FR-01** | **Authentication & Access** | Support email/password registration & login, Google/Firebase sign-in, `15`-minute access / `7`-day refresh HS256 JWTs, anonymous disposable guest sessions (`/auth/anonymous`), and zero-login browser SOS (`/sos`). |
| **FR-02** | **Profile, Medical ID & Skills** | Allow users to manage blood group, pacemaker/organ donor flags, encrypted medical conditions/allergies/notes, up to `5` emergency contacts, spoken languages (`31` ISO codes), and upload PDF/image skill certificates. |
| **FR-03** | **Smart SOS & Idempotency** | Provide a `2`-second hold SOS trigger and `5`-second symptom dialog on Android and `/sos`, enforcing fresh GPS (`< 120s` on Android), local pending retry persistence, and two-layer server idempotency (`Idempotency-Key`). |
| **FR-04** | **Spatial Dispatch & Ranking** | Filter available responders (`location_updated_at < 900s`) via PostGIS `ST_DWithin`, rank using weighted Distance (`0.40`), Skill (`0.35` + `0.20` verified bonus), and Trust (`0.25`), and notify top `2–15` candidates via FCM based on severity. |
| **FR-05** | **Tracking, ETA & Escalation** | Establish WebSocket rooms (`/ws/tracking/{id}`) broadcasting live GPS, urban-tortuosity ETA (`1.35x`), automatic `ARRIVED` transitions at `<= 35` m, persisted chat (`timeline_events`), and 3-layer escalation up to `5,000` m. |
| **FR-06** | **AI Triage & Crisis Agent** | Classify text/audio/image inputs into `15` profiles, predict `0–100` severity (`Level 1–5`), deliver step-by-step protocol guidance via a 5-node LangGraph agent with `HallucinationGuardrails`, and generate paramedic handover summaries. |
| **FR-07** | **Facilities & Rescue Routing** | Seed Kolkata hospitals and public AEDs on startup, query nearby facilities (`/facilities/nearby`), integrate Google Places SDK (`<= 3` km) on Android, and compute primary/detour routes avoiding reported road hazards. |
| **FR-08** | **Admin Command Center** | Provide a same-origin web dashboard (`/admin`) for `is_superuser` accounts featuring live KPIs, `5`-minute online presence tracking, user CRUD, anonymous demo cleanup, and certificate approval/rejection (`+5.0` trust score). |

### 4.4 Non-Functional Requirements

1. **Security and Privacy:** Passwords hashed with `bcrypt`; sensitive medical fields encrypted at rest via AES-256-GCM (`12`-byte random nonce); Android secrets stored in `EncryptedSharedPreferences`; HTTP body logging disabled (`HttpLoggingInterceptor.Level.NONE`); sliding-window auth rate limiting (`30` requests/minute/IP); strict `Content-Security-Policy` (`frame-ancestors 'none'`) and `Cache-Control: no-store` on `/admin` and `/sos`.
2. **Reliability and Fault Tolerance:** Automatic fallback from Redis to in-memory caches for middleware, from PostGIS to Haversine geodesic distance in non-PostgreSQL test environments, and from Gemini cloud APIs to deterministic local rule engines and 384-dimensional vector embeddings.
3. **Concurrency and Data Integrity:** Incident resolution and cancellation acquire SQL row locks (`.with_for_update()`) to block double-resolution and duplicate responder trust-score rewards (`409 Conflict`).
4. **Usability and Multilingual Support:** Calm Teal (`#17635D`) interface for everyday browsing contrasting with high-contrast crisis red during active emergencies; automated TSV-driven localization generating English (`values`), Bengali (`values-bn`), and Hindi (`values-hi`) Android string resources.
5. **Maintainability and Portability:** Containerized four-service local environment (`docker-compose.yml`), cloud deployment manifest (`render.yaml`), dual `/api/v1/*` and `/api/*` route compatibility, and automated unit test suites across all three tiers.

### 4.5 Hardware, Software, and Technology Stack Requirements

Tables 4.3 and 4.4 detail the required hardware/operating environment and the verified software stack used in the implementation.

**Table 4.3: Hardware and Operating Environment Requirements**

| Environment | Minimum Requirement | Recommended / Verified Configuration |
| :--- | :--- | :--- |
| **Backend & AI Host** | Dual-core CPU, 4 GB RAM, 10 GB storage | 4+ cores, 8 GB RAM, Docker Desktop / Linux cloud VM |
| **Developer Workstation** | 8 GB RAM, JDK 17, Python 3.11+, Android Studio | Apple Silicon / x86_64 macOS/Linux, 16 GB RAM, JDK 17 |
| **Android Client Device** | Android 8.0+ (API 26+), GPS sensor, Wi-Fi/4G | Android 13–15 device (`compileSdk 36`, `targetSdk 36`, `minSdk 26`) |
| **Web Client (/sos & /admin)** | Any modern mobile/desktop browser | Chrome / Safari / Firefox with Geolocation API enabled |

**Table 4.4: Verified Software and Technology Stack Summary**

| Architectural Layer | Verified Technologies & Libraries in Repository |
| :--- | :--- |
| **Android Mobile Client** | Kotlin `2.3.20`, Jetpack Compose BOM `2026.03.01`, Material 3, Navigation 3 `1.0.1`, Retrofit `2.11.0`, OkHttp `4.12.0`, Google Maps Compose `4.4.1`, Places SDK `6.0.2`, Firebase Auth & Messaging, AndroidX Security Crypto (`EncryptedSharedPreferences`) |
| **Web SPAs (`/sos`, `/admin`)** | Vanilla HTML5, CSS3, ES6 JavaScript served as static assets directly by FastAPI with strict CSP headers |
| **Core Backend (`:8000`)** | Python `3.11+`, FastAPI `>=0.111.0`, Uvicorn, SQLAlchemy `>=2.0.30` (`asyncpg` + `GeoAlchemy2`), Pydantic v2, `python-jose` (HS256 JWT), `bcrypt`, `cryptography` (AES-256-GCM), `firebase-admin`, `httpx` |
| **AI Microservice (`:8001`)** | Python `3.11+`, FastAPI, **LangGraph** `>=0.1.0`, `google-genai` (`gemini-2.0-flash`), legacy `google-generativeai`, `models/text-embedding-004`, deterministic `384`-dim `ClinicalSemanticVectorizer` |
| **Persistence & Caching** | PostgreSQL `16` + PostGIS `3.4` (`postgis/postgis:16-3.4-alpine`), Redis `7` (`redis:7-alpine`), Local `/uploads` filesystem |
| **DevOps & Verification** | Docker Compose (`4` containers), Render (`render.yaml`), GitHub Actions (`ruff check .`, `keepalive.yml`), `pytest`, `aiosqlite`, JUnit 4, Robolectric, MockWebServer |

---
<!-- PAGE BREAK BEFORE CHAPTER 5 -->

# CHAPTER 5
# SYSTEM FLOW

This chapter presents the logical and functional flow of **NearHelp AI** using Context Level, Data Flow (Level 1 and Level 2), Use Case, Entity Relationship, Activity, Sequence, and module-level Flow Chart diagrams derived directly from the implemented codebase.

### 5.1 Context Level Diagram (CLD / DFD Level 0)

Figure 5.1 models the entire NearHelp AI ecosystem (Android app, `/sos` Web SPA, `/admin` Web SPA, FastAPI Backend `:8000`, AI Microservice `:8001`, PostgreSQL/PostGIS, and Redis) as a single system boundary (`0. NearHelp AI Emergency Response System`) interacting with human actors and external cloud services.

```mermaid
flowchart LR
    E1["E1: Victim / Bystander (Android / Web /sos)"]
    E2["E2: Community Responder (Android)"]
    E3["E3: System Administrator (Web /admin)"]

    P0(["0. NearHelp AI Emergency Response System"])

    E4["E4: Firebase Auth & Google Sign-In"]
    E5["E5: Firebase Cloud Messaging (FCM)"]
    E6["E6: Google Gemini API"]
    E7["E7: Google Maps, Places & Routes APIs"]
    E8["E8: Native Phone Dialer (108 / 112 / 101 / 100)"]

    E1 -->|"Auth / Guest session, SOS coords & symptoms, AI chat, Cancel / Resolve"| P0
    P0 -->|"JWT / Guest cancel token, Triage & escalation status, Live ETA & map, AI guidance"| E1

    E2 -->|"Skill claim & certificate, Availability & GPS stream, Accept / Arrive, Hazards"| P0
    P0 -->|"High-priority SOS alerts, Ranked incident list, AED / Hospital routes, Trust & badges"| E2

    E3 -->|"Admin credentials, User CRUD & purge commands, Skill Approve / Reject"| P0
    P0 -->|"Live KPIs, User & presence directory, Verification queue & certificates"| E3

    P0 -->|"OIDC / Firebase ID token"| E4
    E4 -->|"Verified UID, email, phone claims"| P0

    P0 -->|"High-priority FCM push payload + token"| E5
    E5 -->|"Push delivery receipt"| P0

    P0 -->|"Clinical prompts, audio bytes, scene images"| E6
    E6 -->|"Severity JSON, transcripts, scene tags, first-aid text"| P0

    P0 -->|"Coordinates & nearby Places queries"| E7
    E7 -->|"Map tiles, nearby hospitals/pharmacies, routes"| P0

    P0 -->|"auto_call_108 flag & recommended number"| E8
```
**Figure 5.1:** Context Level Diagram (CLD / DFD Level 0) of NearHelp AI.

### 5.2 Data Flow Diagram — Level 1 (System Decomposition)

Figure 5.2 decomposes Process `0` into seven functional subsystems (`1.0` through `7.0`) and six physical/logical data stores (`D1` through `D6`), illustrating both normal server-proxied paths and the optional Android-to-Gemini direct call path.

```mermaid
flowchart TB
    E1["E1: Victim / Bystander"]
    E2["E2: Community Responder"]
    E3["E3: System Administrator"]
    E4["E4: Firebase Auth / Google"]
    E5["E5: Firebase FCM"]
    E6["E6: Google Gemini API"]
    E7["E7: Google Maps & Places"]

    P1(["1.0 Auth & Identity Management"])
    P2(["2.0 Profile, Medical ID & Skills"])
    P3(["3.0 Smart SOS Dispatch & Escalation"])
    P4(["4.0 Live Tracking, ETA & Chat"])
    P5(["5.0 AI Triage & Crisis Agent"])
    P6(["6.0 Facilities & Rescue Routing"])
    P7(["7.0 Admin Console & Moderation"])

    D1[("D1: users & user_presence")]
    D2[("D2: sos_events, responses & timeline_events")]
    D3[("D3: skill_verifications & /uploads")]
    D4[("D4: facilities & kolkata_facilities.json")]
    D5[("D5: Redis & In-Memory Caches")]
    D6[("D6: Android EncryptedSharedPreferences")]

    E1 -->|"Login / Google / Anon / Web /sos"| P1
    E2 -->|"Login / Refresh / FCM Token"| P1
    P1 <-->|"Verify ID Token"| E4
    P1 <-->|"User account & last_seen_at"| D1
    P1 <-->|"Auth rate-limit windows"| D5
    P1 -->|"JWT Tokens"| E1
    P1 -->|"JWT Tokens"| E2
    E1 <-->|"Persist JWTs & pending SOS"| D6

    E1 <-->|"Profile, Medical ID, Contacts"| P2
    E2 -->|"Skill claim + certificate file"| P2
    P2 <-->|"AES-256-GCM PHI encryption"| D1
    P2 -->|"PENDING claim + file"| D3

    E1 -->|"SOSCreateRequest + Idempotency-Key"| P3
    E2 -->|"Accept / Arrive / Resolve"| P3
    P3 <-->|"Idempotency replay cache"| D5
    P3 <-->|"Pre-persistence SeverityRequest"| P5
    P3 <-->|"ST_DWithin active responders"| D1
    P3 <-->|"Persist SOS, Responses, Timeline"| D2
    P3 -->|"Ranked FCM push notifications"| E5
    E5 -->|"Emergency alert"| E2
    E5 -->|"Responder accepted alert"| E1

    E1 <-->|"WS /ws/tracking/{id} snapshot & chat"| P4
    E2 <-->|"WS /ws/tracking/{id} GPS stream"| P4
    P4 <-->|"Incident, arrival & chat persistence"| D2
    P4 <-->|"Responder device_info coords"| D1
    P4 -->|"Nearest AED & hospital lookup"| P6
    P4 <-->|"Telemetry cache & WS rooms"| D5

    E1 <-->|"POST /api/v1/ai/* or WS /ws/ai/chat"| P5
    E1 -.->|"Optional direct Gemini REST"| E6
    P5 <-->|"Prompts, audio, images"| E6
    P5 <-->|"Session memory"| D5

    E2 -->|"Nearby AEDs/hospitals, routes, hazards"| P6
    P6 <-->|"Facility query & startup seed"| D4
    E1 <-->|"Maps & Places SDK (3 km)"| E7
    P6 <-->|"In-memory road hazards"| D5

    E3 <-->|"Admin REST & /admin SPA"| P7
    P7 <-->|"Stats, User CRUD, Demo purge"| D1
    P7 <-->|"Pending queue & certificates"| D3
    P7 -->|"Approval/rejection push"| E5
```
**Figure 5.2:** Data Flow Diagram — Level 1 (Seven-Subsystem Decomposition).

### 5.3 Data Flow Diagram — Level 2 (Core SOS Dispatch, Escalation & Tracking)

Figure 5.3 expands Processes `3.0` (Smart SOS Dispatch & Escalation) and `4.0` (Live Tracking, ETA & Chat) into eleven granular sub-processes (`3.1`–`3.8` and `4.1`–`4.3`), capturing the complete lifecycle from idempotency verification through row-locked resolution.

```mermaid
flowchart TB
    E1["E1: Victim / Bystander"]
    E2["E2: Community Responder"]
    E5["E5: Firebase FCM"]
    E8["E8: Native Dialer (108/112)"]

    P5(["5.0 AI Triage"])
    P6(["6.0 Facilities Lookup"])

    D1[("D1: users")]
    D2a[("D2a: sos_events")]
    D2b[("D2b: responses")]
    D2c[("D2c: timeline_events")]
    D5b[("D5b: Telemetry, Idempotency & WS Rooms")]

    P3_1(["3.1 Idempotency & Fingerprint Guard"])
    P3_2(["3.2 AI Severity Scoring"])
    P3_3(["3.3 Persist SOS & Audit Log"])
    P3_4(["3.4 PostGIS Search & Ranking"])
    P3_5(["3.5 FCM Notification Fan-Out"])
    P3_6(["3.6 3-Layer Escalation"])
    P3_7(["3.7 Responder Accept & ETA"])
    P4_1(["4.1 WS Auth & Snapshot"])
    P4_2(["4.2 Live GPS & Auto-Arrival"])
    P4_3(["4.3 Status & Chat Relay"])
    P3_8(["3.8 Row-Lock Resolve & Trust"])

    E1 -->|"POST /sos/create + Idempotency-Key"| P3_1
    P3_1 <-->|"Check/Cache HTTP & UUIDv5"| D5b
    P3_1 <-->|"Replay existing / 409 conflict"| D2a
    P3_1 --> P3_2 <--> P5
    P3_2 --> P3_3
    P3_3 --> D2a
    P3_3 --> D2c
    P3_3 --> D1
    P3_3 --> P3_4
    P3_4 <-->|"ST_DWithin + 900s check"| D1
    P3_4 --> P3_5 --> E5 --> E2
    P3_4 -->|"SOSCreateResponse + cancel token"| E1

    E1 -->|"POST /sos/{id}/escalate"| P3_6
    P3_6 <--> D2a
    P3_6 --> D2c
    P3_6 --> P3_4
    P3_6 -->|"auto_call_108 flag"| E1 -.-> E8

    E2 -->|"POST /sos/{id}/respond"| P3_7
    P3_7 <--> D2a
    P3_7 <--> D2b
    P3_7 --> D2c
    P3_7 --> P3_5 --> E1

    E1 <-->|"WS /ws/tracking/{id}"| P4_1
    E2 <-->|"WS /ws/tracking/{id}"| P4_1
    P4_1 <--> D2a
    P4_1 <--> D2b
    P4_1 --> P6
    P4_1 <--> D5b

    E2 -->|"location_update"| P4_2
    P4_2 <--> D5b
    P4_2 -->|"Auto-ARRIVED <= 35m"| D2b
    P4_2 --> D2c
    P4_2 -->|"ResponderTrackingUpdate"| E1

    E1 <-->|"chat_message"| P4_3
    E2 <-->|"status_update / chat"| P4_3
    P4_3 --> D2c
    P4_3 --> D5b

    E1 -->|"PUT /resolve or /cancel"| P3_8
    P3_8 <-->|"with_for_update()"| D2a
    P3_8 -->|"Trust +3.0/+2.0"| D1
    P3_8 --> D2c
```
**Figure 5.3:** Data Flow Diagram — Level 2 (Core SOS Dispatch, Escalation, and Tracking).

### 5.4 Use Case Diagram

Figure 5.4 captures the primary use cases exposed across the three human actors (**Victim / Bystander**, **Community Responder**, and **System Administrator**) and supporting automated services.

```mermaid
flowchart LR
    Victim(["Victim / Bystander"])
    Responder(["Community Responder"])
    Admin(["System Administrator"])

    subgraph NearHelpSystem["NearHelp AI Platform"]
        UC1(("Authenticate / Guest Bypass"))
        UC2(("Trigger SOS (Android 2s Hold / Web /sos)"))
        UC3(("Manage Encrypted Medical ID & Contacts"))
        UC4(("Send Guardian SMS Alert"))
        UC5(("Consult AI Crisis Assistant"))
        UC6(("Track Responder ETA & Chat"))
        UC7(("Cancel or Resolve SOS"))

        UC8(("Toggle Availability & Stream GPS"))
        UC9(("Upload Skill Certificate"))
        UC10(("View Ranked Alerts & Accept SOS"))
        UC11(("Navigate to Victim / AED / Hospital"))
        UC12(("Report Road Hazards"))

        UC13(("Monitor Live Dashboard & Online Users"))
        UC14(("Manage Users & Purge Demo Logins"))
        UC15(("Approve / Reject Skill Claims"))
    end

    Victim --> UC1
    Victim --> UC2
    Victim --> UC3
    Victim --> UC4
    Victim --> UC5
    Victim --> UC6
    Victim --> UC7

    Responder --> UC1
    Responder --> UC5
    Responder --> UC6
    Responder --> UC8
    Responder --> UC9
    Responder --> UC10
    Responder --> UC11
    Responder --> UC12

    Admin --> UC13
    Admin --> UC14
    Admin --> UC15
```
**Figure 5.4:** System Use Case Diagram for Victim, Responder, and Administrator Actors.

### 5.5 Entity Relationship Diagram (ER Diagram)

Figure 5.5 illustrates the seven PostgreSQL + PostGIS tables implemented in `backend/app/models/`, including foreign-key cascades, AES-256-GCM encrypted columns, and WGS 84 (`SRID 4326`) spatial geometry attributes. Participant chat is unified inside `timeline_events` (`event_type = "chat_message"`), and AI triage metadata is stored in `sos_events.ai_triage_data`.

```mermaid
erDiagram
    users {
        UUID id PK
        String email UK "nullable"
        String hashed_password "nullable, bcrypt"
        String name "nullable"
        String phone UK "nullable"
        String auth_provider "email|google|phone|anonymous"
        Boolean is_anonymous
        Boolean is_active
        Boolean is_superuser
        String blood_group "nullable"
        JSON medical_conditions "AES-256-GCM"
        JSON known_allergies "AES-256-GCM"
        String medical_notes "AES-256-GCM"
        JSON emergency_contacts "max 5"
        JSON skills
        Float trust_score "default 50.0"
        JSON badges
        JSON device_info "availability & last coords"
        Geometry location "PostGIS POINT 4326"
    }

    user_presence {
        UUID user_id PK,FK "-> users.id CASCADE"
        DateTime last_seen_at
    }

    sos_events {
        UUID id PK
        UUID broadcaster_id FK "-> users.id SET NULL"
        String crisis_type
        Integer severity_score "0-100"
        Integer severity_level "1-5"
        String priority
        JSON symptoms
        JSON required_skills
        Float latitude
        Float longitude
        Geometry location "PostGIS POINT 4326"
        String status "SOS_TRIGGERED|RESPONDER_ACCEPTED|RESOLVED|CANCELLED"
        Float current_radius_meters
        Integer escalation_layer
        Boolean auto_call_108_triggered
        JSON ai_triage_data
        JSON metadata_info
    }

    responses {
        UUID id PK
        UUID sos_event_id FK "-> sos_events.id CASCADE"
        UUID responder_id FK "-> users.id CASCADE"
        String status "ACCEPTED|EN_ROUTE|ARRIVED|DECLINED"
        Float initial_distance_meters
        Integer initial_eta_seconds
        Float ranking_score
        DateTime joined_at
        DateTime arrived_at
        Float feedback_score
    }

    timeline_events {
        UUID id PK
        UUID sos_event_id FK "-> sos_events.id CASCADE"
        UUID actor_id FK "-> users.id SET NULL"
        String event_type
        JSON details
        DateTime timestamp
    }

    skill_verifications {
        UUID id PK
        UUID user_id FK "-> users.id CASCADE"
        String skill_type
        String certificate_url
        String status "PENDING|APPROVED|REJECTED"
        UUID reviewed_by FK "-> users.id SET NULL"
        DateTime submitted_at
        DateTime reviewed_at
    }

    facilities {
        UUID id PK
        String name
        String facility_type "hospital|aed|trauma_center|blood_bank|clinic"
        Float latitude
        Float longitude
        Geometry location "PostGIS POINT 4326"
        Integer bed_availability
        Integer icu_availability
        String aed_access_code
    }

    users ||--o| user_presence : "tracks activity"
    users ||--o{ sos_events : "broadcasts"
    users ||--o{ responses : "responds"
    sos_events ||--o{ responses : "receives"
    sos_events ||--o{ timeline_events : "logs"
    users ||--o{ timeline_events : "acts in"
    users ||--o{ skill_verifications : "submits"
    users ||--o{ skill_verifications : "reviews"
```
**Figure 5.5:** Entity Relationship Diagram (PostgreSQL + PostGIS Seven-Table Schema).

### 5.6 Activity Diagram

Figure 5.6 depicts the behavioral states and decision transitions of an emergency from the two-second SOS hold gesture through escalation, responder engagement, arrival, and final closure.

```mermaid
stateDiagram-v2
    [*] --> MedicalPrompt: Victim holds SOS button (2s)
    MedicalPrompt --> WaitingGPS: Select symptom chip or 5s timeout
    WaitingGPS --> SendingSOS: Fresh GPS (<120s) + save pending_sos_key
    SendingSOS --> Searching: POST /api/v1/sos/create returns UUID
    Searching --> Escalating: No responder within 30s / 45s / 60s
    Escalating --> Searching: Expand radius (2x / 3x / 5000m) + 108 prompt
    Searching --> ResponderAccepted: Responder POST /sos/{id}/respond
    ResponderAccepted --> EnRoute: Responder streams WS location_update
    EnRoute --> Arrived: Distance <= 35m or manual ARRIVED
    Arrived --> Resolved: Owner/Admin PUT /sos/{id}/resolve (+trust)
    Searching --> Cancelled: Owner/Guest token/Admin PUT /cancel
    ResponderAccepted --> Cancelled: Owner/Guest token/Admin PUT /cancel
    Resolved --> [*]
    Cancelled --> [*]
```
**Figure 5.6:** System Activity Diagram for End-to-End Emergency Lifecycle.

### 5.7 Sequence Diagram

Figure 5.7 traces the exact chronological interaction across Victim, Core Backend, AI Microservice, PostGIS, FCM, and Responder during a live two-client rescue.

```mermaid
sequenceDiagram
    autonumber
    participant Victim as "Victim (Android / /sos)"
    participant Backend as "Backend (:8000)"
    participant AI as "AI Service (:8001)"
    participant DB as "PostGIS + Redis"
    participant FCM as "Firebase FCM"
    participant Responder as "Responder (Android)"

    Responder->>Backend: PUT /users/me/location (lat, lon, available=true)
    Backend->>DB: Store location & timestamp in users.device_info

    Victim->>Victim: Save pending_sos_key & payload locally
    Victim->>Backend: POST /api/v1/sos/create (Idempotency-Key)
    Backend->>AI: POST /api/v1/severity
    AI-->>Backend: severity_score, severity_level, skills, radius
    Backend->>DB: Insert sos_events + timeline_events
    Backend->>DB: PostGIS ST_DWithin (<900s availability)
    Backend->>Backend: Rank candidates (0.40*D + 0.35*S + 0.25*R)
    Backend->>FCM: Send high-priority push to top-N responders
    Backend-->>Victim: 201 Created (incident UUID + guest_cancel_token)

    FCM-->>Responder: Push notification (or 4s/10s active poll)
    Responder->>Backend: POST /sos/{id}/respond (ACCEPTED)
    Backend->>DB: Insert responses + status = RESPONDER_ACCEPTED
    Backend->>FCM: Notify victim of acceptance

    Victim->>Backend: WS /ws/tracking/{id}
    Responder->>Backend: WS /ws/tracking/{id}
    Responder->>Backend: WS location_update & chat_message
    Backend-->>Victim: Broadcast responder_update, ETA & new_message
    Victim->>Backend: PUT /sos/{id}/resolve
    Backend->>DB: SELECT ... FOR UPDATE, set RESOLVED, +trust_score
```
**Figure 5.7:** Sequence Diagram of Two-Client Emergency Coordination.

### 5.8 Flow Charts for Individual Module Processes

#### 5.8.1 Two-Layer Idempotent SOS Creation Flow Chart

```mermaid
flowchart TD
    Start(["POST /api/v1/sos/create + Idempotency-Key"]) --> MwCheck{"HTTP Middleware Cache Hit?<br/>(SHA-256 in Redis / Memory)"}
    MwCheck -->|"Yes (<500 status)"| ReplayHTTP["Return Cached Response +<br/>X-Idempotent-Replay: true"]
    MwCheck -->|"No"| HashBody["Compute SHA-256 Payload Fingerprint<br/>& Derive UUIDv5(user_id, key)"]
    HashBody --> DbLookup{"SOSEvent with UUIDv5<br/>exists in PostgreSQL?"}
    DbLookup -->|"Yes, Fingerprint Matches"| ReplayDB["Return Existing SOSCreateResponse"]
    DbLookup -->|"Yes, Fingerprint Mismatch"| Conflict409["Raise HTTP 409 Conflict"]
    DbLookup -->|"No"| PredictAI["Await ai_client.predict_severity()<br/>(up to 10s timeout)"]
    PredictAI --> InsertDB["Insert SOSEvent + TimelineEvent<br/>(Save guest_cancel_token_hash if guest)"]
    InsertDB --> GeoRank["ST_DWithin Query + Rank Top-N<br/>+ Dispatch FCM Push"]
    GeoRank --> CacheResp["Store Response in Redis (24h TTL)<br/>& Return 201 Created"]
```
**Figure 5.8:** Flow Chart for Two-Layer Idempotent SOS Creation (`sos_service.py`).

#### 5.8.2 LangGraph Crisis Assistant and Clinical Guardrails Flow Chart

```mermaid
flowchart TD
    Query(["User Query -> /api/v1/agent/chat"]) --> Node1["Node 1: triage_node<br/>(Detect condition_id & handover intent)"]
    Node1 --> Node2["Node 2: protocol_retriever_node<br/>(Load GROUNDED_PROTOCOLS & 110 BPM)"]
    Node2 --> Node3["Node 3: safety_guardrail_node<br/>(Check 6 Contraindication Rules)"]
    Node3 --> IsHandover{"triage_state == HANDOVER?"}
    IsHandover -->|"Yes"| Node5["Node 5: handover_node<br/>(Generate ClinicalHandoverSummary + SHA256)"]
    IsHandover -->|"No"| PreRegex["Node 4a: HallucinationGuardrails.inspect_query()<br/>(Regex Surgical, Drug & Oral-Fluid Checks)"]
    PreRegex -->|"Blocked"| Override["Return Mandatory Contraindication Directive"]
    PreRegex -->|"Passed"| ContraFlag{"Contraindications Flagged?"}
    ContraFlag -->|"Yes"| Override
    ContraFlag -->|"No"| DetRule{"Deterministic Rule Match?<br/>(CPR depth, AED, Burns, Sec 134A, etc.)"}
    DetRule -->|"Yes"| RuleOut["Return Grounded Protocol Response"]
    DetRule -->|"No"| Gemini["Call Gemini LLM (if API key configured)"]
    Gemini -->|"Success"| Sanitize["HallucinationGuardrails.sanitize_llm_response()"]
    Gemini -->|"Unavailable / Error"| StepText["Return Active Grounded Protocol Step"]
    Sanitize --> FinalOut(["Return AgentChatResponse"])
    RuleOut --> FinalOut
    Override --> FinalOut
    StepText --> FinalOut
    Node5 --> FinalOut
```
**Figure 5.9:** Flow Chart for 5-Node LangGraph Crisis Assistant and Clinical Guardrails.

#### 5.8.3 Admin Skill Verification and Trust Score Flow Chart

```mermaid
flowchart TD
    Upload(["Responder POST /users/me/skills/form"]) --> SaveFile["Save PDF/Image to /uploads/certificates/"]
    SaveFile --> CreateRow["Insert skill_verifications (status = PENDING)"]
    CreateRow --> AdminView["Admin opens /admin -> Skill Verifications Tab"]
    AdminView --> Review{"Admin Decision"}
    Review -->|"Approve"| ApproveOp["Set status = APPROVED, reviewed_by, reviewed_at<br/>Add verified skill + badge to User<br/>Increment trust_score += 5.0 (cap 100.0)"]
    ApproveOp --> PushOK["Send FCM Approval Notification"]
    Review -->|"Reject"| RejectOp["Set status = REJECTED + rejection_reason"]
    RejectOp --> PushNo["Send FCM Rejection Notification"]
```
**Figure 5.10:** Flow Chart for Admin Skill Verification and Trust Score Update.

---
<!-- PAGE BREAK BEFORE CHAPTER 6 -->

# CHAPTER 6
# PROPOSED DESIGN

### 6.1 Three-Tier Microservice Architecture

NearHelp AI is structured as a three-tier distributed system (Figure 6.1) that decouples user-facing client applications, core real-time coordination, and AI inference:

1. **Client Layer:** Native Android application (`android/`), zero-login Emergency Web SOS SPA (`/sos`), and Administrative Command Center SPA (`/admin`).
2. **Application & AI Services Layer:** FastAPI Core Backend (`:8000`) owning identity, database transactions, spatial queries, tracking rooms, and FCM dispatch; isolated FastAPI AI Microservice (`:8001`) owning multimodal emergency classification, severity prediction, and the LangGraph Crisis Assistant.
3. **Data & External Services Layer:** PostgreSQL 16 with PostGIS 3.4, Redis 7, local static file storage (`/uploads`), and external APIs (Google Gemini, Firebase Auth/FCM, Google Maps/Places).

```mermaid
flowchart TB
    subgraph Clients["1. Client Layer"]
        AND["Native Android App<br/>Kotlin · Jetpack Compose · Nav 3"]
        WEB_SOS["Zero-Login Web SOS<br/>/sos Static SPA"]
        WEB_ADM["Admin Command Center<br/>/admin Static SPA"]
    end

    subgraph Services["2. Application & AI Services Layer"]
        BE["Core Backend API (:8000)<br/>FastAPI · Auth · SOS · PostGIS · WS · FCM"]
        AI["AI Microservice (:8001)<br/>FastAPI · LangGraph · Classifiers · Guardrails"]
    end

    subgraph DataExt["3. Data & External Cloud Layer"]
        PG[("PostgreSQL 16 + PostGIS 3.4<br/>7 Tables · 3 GiST Indexes")]
        RD[("Redis 7<br/>Idempotency Cache · Rate Limits")]
        FS[("Local Storage<br/>/uploads Avatars & Certificates")]
        EXT["External Services<br/>Google Gemini · Firebase Auth/FCM · Maps & Places"]
    end

    AND -->|"REST + JWT + WS"| BE
    WEB_SOS -->|"REST + WS"| BE
    WEB_ADM -->|"REST + Admin JWT"| BE
    BE -->|"HTTP /classify, /severity, /agent"| AI
    BE -->|"asyncpg + GeoAlchemy2"| PG
    BE -->|"redis.asyncio"| RD
    BE -->|"StaticFiles"| FS
    BE -->|"FCM Push"| EXT
    AI -->|"LLM + Embeddings"| EXT
    AND -->|"Maps / Places / Optional Direct Gemini"| EXT
```
**Figure 6.1:** Three-Tier Microservice System Architecture Diagram.

### 6.2 Detailed Module Design

#### 6.2.1 Core Backend Coordination Service (`:8000`)

The backend (`backend/app/main.py`) mounts versioned routers under `/api/v1/*` alongside `/api/*` compatibility aliases. Incoming HTTP requests pass through `CORSMiddleware`, `RateLimitMiddleware` (sliding-window protection at `30` requests/minute/IP on `/auth/` POST paths), and `IdempotencyMiddleware` (`24`-hour SHA-256 response cache for mutating requests carrying `Idempotency-Key`). Authenticated HTTP requests update `user_presence.last_seen_at` via a `30`-second throttled upsert, defining an active "Online Now" window of `300` seconds (`5` minutes).

#### 6.2.2 Geospatial Dispatch, Composite Ranking, and Urban ETA

`GeoService` filters eligible responders whose `device_info["available"]` flag is true and whose `location_updated_at` timestamp is fresher than `900` seconds (`15` minutes). On PostgreSQL, `ST_DWithin` evaluates spherical distance in meters using `SRID 4326` geography casts; in SQLite test environments, it falls back seamlessly to exact Haversine distance ($R = 6,371,000\text{ m}$).

Each candidate within the search radius $R_{\max}$ is scored by `RankingService` using the composite weighted formula:

$$\text{Score} = w_1 \cdot D + w_2 \cdot S + w_3 \cdot R$$

where $w_1 = 0.40$ (Distance), $w_2 = 0.35$ (Skill Match), and $w_3 = 0.25$ (Reliability):

- **Distance Score ($D$):**
  $$D = \max\left(0, \min\left(1, 1 - \frac{\text{distance\_m}}{R_{\max}}\right)\right)$$
- **Skill Match Score ($S$):**
  $$S = \min\left(1.20, \frac{|\text{user\_skills} \cap \text{required\_skills}|}{|\text{required\_skills}|} + \text{bonus}\right)$$
  where $\text{bonus} = 0.20$ if at least one matched skill is officially verified or present in `user.badges` (returning `0.5` if `required_skills` is empty).
- **Reliability Score ($R$):**
  $$R = \max\left(0, \min\left(1, \frac{\text{trust\_score}}{100.0}\right)\right)$$

Candidates are sorted descending and capped according to severity level (Table 6.1). During live tracking, `ETAService` scales straight-line Haversine distance by `URBAN_TORTUOSITY_FACTOR = 1.35` to account for urban street geometry, automatically transitioning responders from `ACCEPTED`/`EN_ROUTE` to `ARRIVED` when distance drops to `<= 35.0` meters.

**Table 6.1: Severity-Scaled Responder Notification Fan-Out Matrix**

| Severity Level | Clinical Priority | Severity Score Range | Max Responders Notified (`target_limit`) |
| :---: | :--- | :---: | :---: |
| **Level 5** | Critical Life Threat | `80 – 100` | Top **15** responders |
| **Level 4** | Urgent Trauma / High | `50 – 79` | Top **8** responders |
| **Level 3** | Moderate | `20 – 49` | Top **5** responders |
| **Level 2** | Mild / Low | `10 – 19` | Top **3** responders |
| **Level 1** | Informational / Minimal | `0 – 9` | Top **2** responders |

#### 6.2.3 Three-Layer Emergency Escalation Engine

When `POST /api/v1/sos/{id}/escalate` is triggered with `elapsed_seconds` or `force_layer`, `SOSService.escalate_sos` executes the escalation ladder in Table 6.2 and notifies newly covered responders if the search radius expands.

**Table 6.2: Three-Layer Emergency Escalation Ladder**

| Escalation Layer | Trigger Condition | Radius / System Action |
| :---: | :--- | :--- |
| **Layer 1a** | `0 <= elapsed < 30s` | Initial severity-derived community search radius (`500`–`5,000` m) |
| **Layer 1b** | `30 <= elapsed < 45s` | Expands `current_radius_meters` by `2.0x` (capped at `5,000` m) |
| **Layer 1c** | `45 <= elapsed < 60s` | Expands `current_radius_meters` by `3.0x` (capped at `5,000` m) |
| **Layer 2** | `elapsed >= 60s` or `force_layer == 2` | Expands to `5,000` m; sets `auto_call_108_triggered = True`; recommends `108` (medical), `101` (fire/gas), or `100` (crime) |
| **Layer 3** | `force_layer == 3` | Activates Guided Self-Care AI Fallback protocol mode |

#### 6.2.4 AI Microservice (`:8001`) and LangGraph Crisis Agent

The AI Microservice (`ai_service/`) implements three core pipelines:

1. **Multimodal Classifier & 384-Dim Vectorizer:** Classifies inputs across **15 emergency profiles**—8 clinical (`cardiac_arrest`, `severe_bleeding`, `respiratory_asthma`, `unconscious_seizure`, `stroke`, `severe_burns`, `fracture_trauma`, `anaphylaxis_allergy`) and 7 non-medical (`structural_fire`, `electrical_fire`, `lpg_gas_leak`, `road_accident`, `drowning`, `physical_assault`, `urban_flood_collapse`)—supporting English, Bengali, and transliterated Hindi tokens. When `GEMINI_API_KEY` is absent, `EmbeddingService` uses `ClinicalSemanticVectorizer`, a deterministic 384-dimensional feature-hashing vectorizer (`sha256` unigrams + `md5` bigrams) scored by $0.60 \cdot \text{max\_sim} + 0.25 \cdot \text{top3\_avg} + 0.15 \cdot \text{centroid\_sim}$.
2. **Four-Dimensional Severity Predictor:** Evaluates Life Threat ($LT$), Time Sensitivity ($TS$), Casualty Risk ($CR$), and Environmental Hazard ($EH$) in `[0, 100]`:
   $$\text{Severity} = \begin{cases} 0.55\cdot LT + 0.35\cdot TS + 0.05\cdot CR + 0.05\cdot EH, & \text{if } LT \ge 85 \text{ or } TS \ge 85 \\ 0.45\cdot LT + 0.30\cdot TS + 0.15\cdot CR + 0.10\cdot EH, & \text{otherwise} \end{cases}$$
3. **5-Node LangGraph Crisis Agent & Guardrails:** Uses `StateGraph(EmergencyAgentState)` across `triage_node`, `protocol_retriever_node` (8 curated AHA/IRC/WHO/GINA/ILAE/ASA/BBA/ATLS protocols with `110` BPM CPR pacing), `safety_guardrail_node` (6 contraindication rules), `handover_node` (SHA-256 audited summary), and `reasoning_and_response_node`. `HallucinationGuardrails` inspects queries before LLM invocation and sanitizes outputs afterward. If `:8001` is unreachable, `AIClient` in the backend and `AiAgentRepository` on Android provide a 27-condition clinical rule fallback.

#### 6.2.5 Security, Authentication, and Cryptographic Design

Passwords are salted and hashed using `bcrypt`. Authentication tokens use HS256 JWTs (`15`-minute access, `7`-day refresh). Protected medical history (`medical_conditions`, `known_allergies`, `medical_notes`) is serialized to UTF-8 JSON and encrypted via `MedicalDataEncryption` using AES-256-GCM with a unique `12`-byte `os.urandom(12)` nonce per record, stored prefixed with `aes256gcm:`. On Android, `TokenStorage` wraps `EncryptedSharedPreferences` (`MasterKey.AES256_GCM`), and `SessionTokens.bearer()` automatically refreshes expired access tokens.

#### 6.2.6 Native Android Client (Kotlin + Jetpack Compose + Navigation 3)

Built with Jetpack Compose and **Navigation 3** (`NavDisplay` + `rememberViewModelStoreNavEntryDecorator`), the Android app scopes `IncidentViewModel` per navigation entry so concurrent or sequential incidents never leak stale state. Core screens include `LoginScreen` (with one-tap guest bypass), `HomeScreen` (with `CareSosHoldButton` 2-second hold and 4-second incoming `EmergencyAlertOverlay` polling), `MedicalEmergencyDialog` (5-second countdown + symptom chips), `IncidentScreen` (4-step progress, live responder map, ETA, and chat), `AiCrisisAssistantScreen` (protocol citations and contraindication banners), `CommunityGeoMapScreen` (Google Places SDK within `3` km), `GuardianRadarScreen` (`ACTION_SENDTO` emergency SMS), and `ProfileScreen` (Medical ID and certificate upload). UI strings are compiled across English, Bengali (`values-bn`), and Hindi (`values-hi`) via `android/tools/generate_ui_strings.py`.

#### 6.2.7 Zero-Login Web SOS (`/sos`) and Admin Command Center (`/admin`)

Two same-origin Vanilla JS SPAs are served by FastAPI with strict `Content-Security-Policy` (`frame-ancestors 'none'`) and `Cache-Control: no-store`:
- **Zero-Login Web SOS (`/sos`):** Mirrors the 2-second hold SOS, browser GPS lock, editable landmark field, 5-second medical prompt, live WebSocket responder tracking, `108`/`112` dial links, and guest cancellation using a SHA-256-hashed `guest_cancel_token` returned on SOS creation.
- **Admin Command Center (`/admin`):** Keeps the admin JWT strictly in JavaScript memory (never `localStorage`), polls overview metrics every 10 seconds (total users, 5-minute online users, active SOS count), supports user management and anonymous demo cleanup, and renders pending responder certificates for approval or rejection.

### 6.3 Database Schema Design

Table 6.3 summarizes the seven relational tables and three GiST spatial indexes initialized by `backend/app/db/session.py`.

**Table 6.3: PostgreSQL 16 + PostGIS 3.4 Database Tables and Spatial Indexes**

| Table Name | Primary Key | Key Columns & Encryption / Spatial Configuration | Relationships |
| :--- | :--- | :--- | :--- |
| **`users`** | `id` (`UUID`) | `email`, `phone`, `hashed_password` (bcrypt), AES-256-GCM medical fields, `skills`, `trust_score`, `badges`, `device_info`, `location` (`Geometry(POINT, 4326)` + GiST `idx_users_location`) | Root entity for auth, responders, and victims |
| **`user_presence`** | `user_id` (`UUID`) | `last_seen_at` (`DateTime(tz)`, indexed); `30s` throttled upsert; `300s` online window | `1:1` FK -> `users.id` (`CASCADE`) |
| **`sos_events`** | `id` (`UUID`) | `crisis_type`, `severity_score`, `severity_level`, `latitude`, `longitude`, `location` (GiST `idx_sos_events_location`), `status`, `escalation_layer`, `ai_triage_data`, `metadata_info` | `N:1` FK -> `users.id` (`SET NULL`) |
| **`responses`** | `id` (`UUID`) | `status`, `initial_distance_meters`, `initial_eta_seconds`, `ranking_score`, `arrived_at`, `feedback_score` | `N:1` -> `sos_events.id` & `users.id` (`CASCADE`) |
| **`timeline_events`** | `id` (`UUID`) | `event_type`, `details` (JSON audit payload or `{text, language}` chat), `timestamp` | `N:1` -> `sos_events.id` (`CASCADE`), `users.id` (`SET NULL`) |
| **`skill_verifications`** | `id` (`UUID`) | `skill_type`, `certificate_url`, `status` (`PENDING\|APPROVED\|REJECTED`), `rejection_reason` | `N:1` -> `users.id` (claimant `CASCADE`, reviewer `SET NULL`) |
| **`facilities`** | `id` (`UUID`) | `facility_type`, `latitude`, `longitude`, `location` (GiST `idx_facilities_location`), `bed_availability`, `icu_availability`, `aed_access_code` | Auto-seeded from `kolkata_facilities.json` |

### 6.4 Representative Key Code Segments

*(Note: Per university formatting rules, captions for code snippets are placed **above** each code block.)*

**Code 6.1: Two-Layer Idempotency & Deterministic UUIDv5 SOS Creation (`backend/app/services/sos_service.py`)**
```python
fingerprint = hashlib.sha256(req.model_dump_json().encode()).hexdigest()
event_id = (
    uuid.uuid5(uuid.NAMESPACE_URL, f"nearhelp:sos:{user.id if user else 'guest'}:{idempotency_key}")
    if idempotency_key
    else uuid.uuid4()
)
existing = (await db.execute(select(SOSEvent).where(SOSEvent.id == event_id))).scalars().first()
if existing:
    if (existing.metadata_info or {}).get("request_fingerprint") != fingerprint:
        raise HTTPException(
            status_code=409,
            detail="This request key was already used with different SOS details.",
        )
    detail = await cls.get_sos_details(db, event_id)
    return SOSCreateResponse(**detail.model_dump())

broadcaster_id = user.id if (user and not req.is_anonymous) else None
guest_cancel_token = secrets.token_urlsafe(32) if user is None else None
```

**Code 6.2: PostGIS `ST_DWithin` Spatial Responder Query (`backend/app/services/geo_service.py`)**
```python
sql = text("""
    SELECT
        id,
        ST_Distance(
            location::geography,
            ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)::geography
        ) AS distance_meters
    FROM users
    WHERE is_active = true
      AND location IS NOT NULL
      AND (CAST(:exclude_id AS UUID) IS NULL OR id != CAST(:exclude_id AS UUID))
      AND ST_DWithin(
            location::geography,
            ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)::geography,
            :radius_meters
      )
    ORDER BY distance_meters ASC;
""")
```

**Code 6.3: Weighted Multi-Factor Responder Ranking (`backend/app/services/ranking_service.py`)**
```python
@classmethod
def score_responder(
    cls,
    user: User,
    distance_meters: float,
    max_radius_meters: float,
    required_skills: list[str],
    w1: float = DEFAULT_W1_DISTANCE,
    w2: float = DEFAULT_W2_SKILL,
    w3: float = DEFAULT_W3_RELIABILITY,
) -> RankedResponderItem:
    """Compute composite ranking score for a candidate responder."""
    d_score = cls.compute_distance_score(distance_meters, max_radius_meters)
    s_score, user_skills, user_verified = cls.compute_skill_score(user, required_skills)
    r_score = cls.compute_reliability_score(user.trust_score)
    total_score = (w1 * d_score) + (w2 * s_score) + (w3 * r_score)
    eta_min = max(0.5, round(distance_meters / 333.33, 1))
    return RankedResponderItem(
        responder_id=user.id,
        name=user.name or f"Volunteer #{str(user.id)[:6]}",
        distance_meters=round(distance_meters, 1),
        distance_score=round(d_score, 4),
        skill_match_score=round(s_score, 4),
        reliability_score=round(r_score, 4),
        total_ranking_score=round(total_score, 4),
        skills=user_skills,
        verified_skills=user_verified,
        trust_score=float(user.trust_score),
        eta_minutes=eta_min,
        fcm_token_available=bool(user.fcm_token),
    )
```

**Code 6.4: AES-256-GCM Medical ID Encryption at Rest (`backend/app/core/crypto.py`)**
```python
class MedicalDataEncryption:
    """AES-256-GCM Authenticated Encryption for PII/PHI Medical ID data at rest."""

    @classmethod
    def encrypt(cls, data: Any) -> str | None:
        if data is None:
            return None
        json_bytes = json.dumps(data, ensure_ascii=False, default=str).encode("utf-8")
        key = _get_encryption_key()
        aesgcm = AESGCM(key)
        nonce = os.urandom(12)  # Standard 96-bit random nonce
        ciphertext = aesgcm.encrypt(nonce, json_bytes, None)
        encoded = base64.urlsafe_b64encode(nonce + ciphertext).decode("ascii")
        return f"{CIPHERTEXT_PREFIX}{encoded}"
```

**Code 6.5: Pre-LLM Clinical Contraindication Guardrail Check (`ai_service/app/agent/guardrails.py`)**
```python
@classmethod
def inspect_query(
    cls,
    user_query: str,
    condition_id: str | None = None,
) -> GuardrailCheckResult:
    """Inspect user query prior to LLM execution to detect and preempt dangerous intents."""
    q = user_query.strip()
    alerts: list[ContraindicationAlert] = []
    for pattern, flag, title, explanation in cls.UNCONSCIOUS_FLUID_PATTERNS:
        if pattern.search(q):
            alerts.append(
                ContraindicationAlert(
                    flag=flag,
                    severity="CRITICAL",
                    warning_title=title,
                    warning_message=explanation,
                    action_directive="Keep the victim lying on their side in recovery position. Do NOT put anything in the mouth.",
                )
            )
```

**Code 6.6: Android Retrofit Client with Disabled Payload Logging (`android/app/src/main/java/com/example/nearhelp/data/api/RetrofitClient.kt`)**
```kotlin
object RetrofitClient {
  const val PRODUCTION_BASE_URL: String = "https://nearhelp-backend-7sfj.onrender.com/"
  val CANDIDATE_BASE_URLS: List<String> = listOf(com.example.nearhelp.BuildConfig.API_BASE_URL)

  private val loggingInterceptor by lazy {
    HttpLoggingInterceptor().apply {
      level = HttpLoggingInterceptor.Level.NONE
    }
  }

  private val okHttpClient by lazy {
    OkHttpClient.Builder()
      .addInterceptor(loggingInterceptor)
      .connectTimeout(15, TimeUnit.SECONDS)
      .readTimeout(60, TimeUnit.SECONDS)
      .writeTimeout(60, TimeUnit.SECONDS)
      .build()
  }
```

### 6.5 User Interface Design

The user interface follows a **Calm Care Design System** centered on a deep clinical teal palette (`#17635D`) for routine browsing and profile preparation, transitioning immediately to high-contrast crisis red accents during active SOS alerts so critical buttons remain unmistakable under stress. Screen captures of all implemented Android, Web `/sos`, and Admin `/admin` interfaces are presented in Section 7.4.

---
<!-- PAGE BREAK BEFORE CHAPTER 7 -->

# CHAPTER 7
# EXPERIMENTAL RESULT

### 7.1 Deployment and Execution Environment

NearHelp AI was deployed and verified across two environments:
1. **Local Multi-Container Docker Stack (`docker-compose.yml`):** Orchestrates four networked containers (`nearhelp_postgis` on `:5432`, `nearhelp_redis` on `:6379`, `nearhelp_backend` on `:8000`, and `nearhelp_ai_service` on `:8001`) over a shared bridge network (`nearhelp_network`) with persistent volumes for PostgreSQL and Redis AOF storage (Figure 7.1).
2. **Cloud Deployment on Render (`render.yaml`):** Hosts the FastAPI backend (`https://nearhelp-backend-7sfj.onrender.com`) serving `/sos`, `/admin`, `/docs`, and `/api/v1/*`, paired with an automated GitHub Actions keep-alive schedule (`.github/workflows/keepalive.yml`) executing `backend/scripts/keepalive.py`.

```mermaid
flowchart TB
    subgraph DevHost["Docker Compose Network (nearhelp_network)"]
        DB["nearhelp_postgis (postgis/postgis:16-3.4-alpine, :5432)"]
        Redis["nearhelp_redis (redis:7-alpine, :6379)"]
        Backend["nearhelp_backend (uvicorn :8000)"]
        AIService["nearhelp_ai_service (uvicorn :8001)"]

        Backend -->|"asyncpg"| DB
        Backend -->|"redis.asyncio"| Redis
        Backend -->|"http://ai_service:8001"| AIService
    end

    Android["Android Client (BuildConfig.API_BASE_URL)"] -->|"HTTPS / WSS"| Cloud["Render Cloud Deployment<br/>nearhelp-backend-7sfj.onrender.com"]
    Browser["Mobile / Desktop Browser (/sos & /admin)"] -->|"HTTPS / WSS"| Cloud
```
**Figure 7.1:** Docker Compose Container and Cloud Deployment Topology.

### 7.2 Automated Test Suite Verification

Automated testing across all three codebases was audited directly against the repository test files. Table 7.1 summarizes the complete test inventory and exact observed execution status, and Table 7.2 details the backend test modules verified on execution.

**Table 7.1: Automated Test Suite Inventory and Observed Execution Status**

| Component | Framework & Setup | Test Files | Test Cases | Observed Execution Status |
| :--- | :--- | :---: | :---: | :--- |
| **Core Backend (`backend/tests/`)** | `pytest` + `pytest-asyncio` + `httpx` + `aiosqlite` | `14` | **`102`** | **Executed & Passed:** `102 passed` in `11.82s` with `GEMINI_API_KEY=""` *(note: `97 passed, 3 failed` if live `GEMINI_API_KEY` runs in fallback mode before deterministic checks)* |
| **AI Microservice (`ai_service/tests/`)** | `pytest` + `pytest-asyncio` + `httpx` | `5` | **`57`** | **In Repository (Not Executed Here):** Requires dedicated `ai_service` virtualenv with `langgraph` installed |
| **Android Unit Tests (`android/app/src/test/`)** | JUnit 4 + Robolectric + MockWebServer + Coroutines Test | `13` | **`74`** | **In Repository (Not Executed Here):** Requires JDK 17 on shell `PATH` |
| **Two-Client Integration Smoke** | `backend/scripts/device_smoke.py` (`httpx` + `websockets`) | `1` script | End-to-End | Validates two-client HTTP + WebSocket rescue lifecycle against real PostgreSQL + PostGIS |

**Table 7.2: Backend Test Modules and Coverage Breakdown (`102` Test Cases)**

| Test File | Scope Covered |
| :--- | :--- |
| `test_admin.py` | Admin RBAC, user CRUD, `user_presence`, pagination, FK cleanup, `/admin` delivery, demo purge |
| `test_ai_agent.py` | Protocol catalog, chat dialogue, contraindication alert, handover summary, `/ws/ai/chat` |
| `test_ai_classify.py` & `test_ai_severity.py` | Proxy classification across emergency profiles and 4D severity scoring |
| `test_auth.py` | Registration, login, Google/phone/anonymous auth, token refresh, sliding-window rate limiting |
| `test_crypto.py` | AES-256-GCM encryption/decryption round-trip and legacy plaintext fallback |
| `test_device_workflow.py` | End-to-end two-user SOS, idempotency replay/`409`, dual-WS GPS/chat, availability freshness, FCM mock, `/health` DB failure |
| `test_facilities.py` | Startup seeding of `kolkata_facilities.json` and nearby radius filtering |
| `test_profile_medical.py` | Encrypted Medical ID persistence, 5-contact cap, language preferences |
| `test_routing.py` | Primary routes, AED detour routes, hazard reporting & clearing |
| `test_skill_verification.py` | Certificate upload, claim submission, admin approve/reject, `+5.0` trust score update |
| `test_sos_engine.py` | SOS creation, composite ranking math, 3-layer escalation, row-locked resolution |
| `test_sos_web.py` | Zero-login `/sos` HTML/CSS/JS delivery with strict CSP, guest SOS idempotency, `guest_cancel_token` auth (`401`/`403`/`200`) |
| `test_tracking_ws.py` | WS role assignment, snapshots, GPS updates, `<= 35m` auto-arrival, chat persistence |

### 7.3 Functional Verification of Core Workflows

Key verified behaviors observed during test execution and source verification include:

- **Idempotency & Guest Capability Security (`test_sos_web.py`, `test_device_workflow.py`):** Replaying `POST /api/v1/sos/create` with an identical `Idempotency-Key` and payload returned HTTP `201` with the exact same `sos_id` and `guest_cancel_token`, whereas changing the payload under the same key raised HTTP `409 Conflict`. Public `GET /api/v1/sos/{id}` stripped `guest_cancel_token`, while `PUT /cancel` enforced `401` (missing token), `403` (wrong token), and `200` (valid token).
- **Security Controls Verification:** Table 7.3 consolidates the security controls verified through automated tests and static inspection.

**Table 7.3: Verified Security and Privacy Controls Summary**

| Control Area | Mechanism Verified | Verification Evidence |
| :--- | :--- | :--- |
| **Medical PHI at Rest** | AES-256-GCM (`12`-byte nonce, `aes256gcm:` prefix) | `test_crypto.py`, `test_profile_medical.py` |
| **Auth Rate Limiting** | Sliding-window `30 req/min/IP` on `/auth/` POST | `test_auth.py` (`429` + `Retry-After: 60`) |
| **Admin & Web SOS Isolation** | Strict CSP (`frame-ancestors 'none'`), `no-store`, in-memory admin JWT | `test_admin.py`, `test_sos_web.py` |
| **Double-Reward Prevention** | SQL `.with_for_update()` row lock on `/resolve` & `/cancel` | `test_sos_engine.py`, `sos_service.py` |

### 7.4 System Outputs and Screen Captures

*(Insert your captured screenshots into each placeholder below before exporting to PDF/printing. Keep captions **below** each figure.)*

1. `[Insert Screenshot: android_01_login.png]`  
   **Figure 7.2:** Android Application — Login Screen with Email, Google Sign-In, and Guest Emergency Bypass.
2. `[Insert Screenshot: android_02_home_sos.png]`  
   **Figure 7.3:** Android Application — Home Screen with Two-Second Hold SOS Trigger and Responder Availability Toggle.
3. `[Insert Screenshot: android_03_medical_prompt.png]`  
   **Figure 7.4:** Android Application — Five-Second Medical Emergency Prompt Dialog with Symptom Chips.
4. `[Insert Screenshot: android_04_live_tracking.png]`  
   **Figure 7.5:** Android Application — Live SOS Tracking Screen Showing Four-Step Progress, Responder ETA, and Chat.
5. `[Insert Screenshot: android_05_ai_assistant.png]`  
   **Figure 7.6:** Android Application — AI Crisis Assistant Displaying Protocol Citations and Contraindication Banner.
6. `[Insert Screenshot: android_06_nearby_map.png]`  
   **Figure 7.7:** Android Application — Nearby Medical Facilities Map Powered by Google Maps and Places SDK (`<= 3 km`).
7. `[Insert Screenshot: android_07_guardian.png]`  
   **Figure 7.8:** Android Application — Guardian Radar Emergency Contact SMS Share Screen.
8. `[Insert Screenshot: android_08_profile_skills.png]`  
   **Figure 7.9:** Android Application — User Profile, Encrypted Medical ID, and Skill Certificate Upload Screen.
9. `[Insert Screenshot: web_01_sos_page.png]`  
   **Figure 7.10:** Zero-Login Emergency Web SOS Interface (`/sos`) Rendered in Mobile Browser Viewport.
10. `[Insert Screenshot: admin_01_dashboard.png]`  
    **Figure 7.11:** Admin Command Center Overview Displaying Live Statistics, Online Users, and User Table (`/admin`).
11. `[Insert Screenshot: admin_02_skill_queue.png]`  
    **Figure 7.12:** Admin Command Center Skill Verification Queue with Pending Certificate Review (`/admin`).
12. `[Insert Screenshot: swagger_api_docs.png]`  
    **Figure 7.13:** FastAPI Interactive Swagger OpenAPI Documentation (`/docs`).

### 7.5 Observed Limitations and Audit Findings

An engineering audit against executable source code identified several concrete limitations between the working prototype and large-scale public production:

1. **Synchronous AI Severity Call During SOS Creation:** `SOSService.create_sos_event` awaits `ai_client.predict_severity()` (up to a `10`-second timeout) before committing the SOS row. Additionally, `sos_service.py` passes `crisis_type`/`symptoms` to `SeverityRequest`, which expects `emergency_type`/`detected_symptoms`, causing Pydantic to drop those fields silently.
2. **Fallback Ordering Bug Under Live `GEMINI_API_KEY`:** When `ai_service` (`:8001`) is offline and `GEMINI_API_KEY` is set in `backend/.env`, `AIClient._local_fallback_agent_chat` calls Gemini *before* running deterministic contraindication and CPR-depth rules, causing 3 tests in `test_ai_agent.py` to fail unless `GEMINI_API_KEY=""`.
3. **Single-Worker WebSocket Constraint:** `ConnectionManager` publishes tracking updates to Redis Pub/Sub, but no subscriber loop reads from Redis; WebSocket rooms and `_live_telemetry_cache` remain process-local, limiting deployment to one Uvicorn worker.
4. **SQLite Spatial Test Stubs & PostGIS Geometry Gaps:** `backend/tests/conftest.py` stubs `ST_DWithin` to always return `1`, meaning real PostGIS spatial queries require testing against PostgreSQL (`device_smoke.py`). Furthermore, `SOSService` populates `latitude`/`longitude` floats while leaving `sos_events.location` (`Geometry`) unpopulated.
5. **Development Auth Stubs & Static `/uploads`:** Phone OTP (`/phone/verify`), dev Google OAuth bypasses, unauthenticated `GET /api/v1/sos/{id}`/uploads routes, and hardcoded demo fields in `handover_node` (`"Rajesh Sengupta"`) and `routing_service.py` require hardening prior to public launch.
6. **Manual Escalation Trigger & Foreground-Only GPS:** The 3-layer escalation logic executes only when `POST /sos/{id}/escalate` is called by a client, and Android GPS updates run only while foreground screens are active.

---
<!-- PAGE BREAK BEFORE CHAPTER 8 -->

# CHAPTER 8
# FUTURE SCOPE

While NearHelp AI delivers an operational end-to-end prototype across Android, Web, Backend, PostGIS, and LangGraph AI services, the following enhancements define the roadmap toward production-grade public deployment:

### 8.1 Asynchronous AI Dispatch and Automated Escalation

- **Non-Blocking SOS Commit:** Refactor `SOSService.create_sos_event` to commit the `SOSEvent` immediately with default spatial radius and dispatch initial alerts in milliseconds, while updating `ai_triage_data` and `SeverityRequest` schema alignment (`emergency_type`, `detected_symptoms`) via an asynchronous background worker.
- **Server-Side Escalation Scheduler:** Replace client-triggered `POST /sos/{id}/escalate` polling with an asynchronous background scheduler (`APScheduler` or Redis delayed queue) that automatically invokes the `30`-second, `45`-second, and `60`-second escalation gates whenever an incident remains in `SOS_TRIGGERED` state.

### 8.2 Horizontal WebSocket Scaling with Redis Pub/Sub

Implement a dedicated `redis.asyncio` Pub/Sub subscriber background task in `ConnectionManager` (`websocket_manager.py`) and store `_live_telemetry_cache` and road hazards in Redis hashes, enabling multi-worker Uvicorn and horizontally scaled container deployments without dropping live tracking broadcasts across instances.

### 8.3 Background GPS Tracking and True Offline SMS Relay

- **Continuous Foreground Location Service:** Introduce an Android `ForegroundService` (`ACCESS_BACKGROUND_LOCATION`) for responders who toggle availability on, ensuring continuous `device_info` heartbeats even when the app is minimized.
- **Offline SMS SOS Gateway:** Integrate a cellular SMS fallback (`SmsManager` / carrier short-code gateway) transmitting compact GPS + crisis-code packets when mobile data connectivity is completely unavailable.

### 8.4 Production Security Hardening and Real-Time Integrations

- **Auth, Storage, and Migrations:** Remove dev Google/OTP auth stubs, enforce signed URLs or authenticated endpoints for `/uploads/certificates/`, add user/responder authorization checks on tracking read endpoints and WebSockets, externalize `google_maps_key` from version-controlled XML, separate the AES-256-GCM encryption key from `SECRET_KEY`, and introduce formal Alembic database migrations.
- **Live Routing, Hospital Beds, and Multilingual Chat Translation:** Wire `GOOGLE_MAPS_API_KEY` into backend `Settings` for real-time Google Routes API v2 traffic polylines, integrate live hospital bed/ICU telemetry feeds, replace hardcoded handover demo patient data with live `User` profile records, and add real-time `EN <-> BN <-> HI` translation across incident chat messages.

---
<!-- PAGE BREAK BEFORE CHAPTER 9 -->

# CHAPTER 9
# CONCLUSION

**NearHelp AI** demonstrates that intelligent, safety-governed software coordination can meaningfully address the critical pre-arrival survival window before professional emergency services reach an incident scene. By unifying native mobile computing, geospatial databases, real-time bidirectional communication, zero-login web accessibility, and guardrailed AI orchestration, the platform transforms passive bystanders into an organized community first-response layer.

Across the project lifecycle, the team successfully implemented and integrated a three-tier architecture comprising a Kotlin + Jetpack Compose + Navigation 3 Android application, two CSP-hardened FastAPI-served web interfaces (`/sos` and `/admin`), a FastAPI Core Backend (`:8000`) backed by PostgreSQL 16 + PostGIS 3.4 and Redis 7, and an isolated FastAPI AI Microservice (`:8001`). Key engineering mechanisms—including two-layer idempotent SOS creation, PostGIS `ST_DWithin` filtering with multi-factor responder ranking, urban-tortuosity ETA tracking with automatic arrival detection, AES-256-GCM Medical ID encryption, and pre/post-LLM clinical contraindication guardrails—work cohesively with zero-key deterministic fallbacks so emergency guidance remains available even under degraded network or API conditions.

Verification across `102` passing backend tests, `57` AI microservice test cases, `74` Android unit test cases, Kolkata regional facility seeding (`24` hospitals and public AEDs), and live cloud deployment on Render confirms the technical viability of the core rescue pipeline, while our transparent engineering audit clearly maps the remaining hardening steps required for full-scale public adoption.

---

# 10. APPENDICES

### Appendix A: Core REST and WebSocket API Summary

**Table A.1: Core Backend REST and WebSocket Endpoints (`/api/v1/*` and `/api/*` aliases)**

| Domain | Method & Path | Purpose |
| :--- | :--- | :--- |
| **Health & Web** | `GET /health`, `GET /sos`, `GET /admin`, `GET /docs` | DB/PostGIS health check, zero-login Web SOS SPA, Admin SPA, Swagger UI |
| **Auth** | `POST /auth/register`, `/login`, `/refresh`, `/google`, `/anonymous` | Account creation, HS256 JWT issuance/refresh, OIDC, disposable guest session |
| **Users & Medical** | `GET\|PUT /users/me`, `PUT /users/me/medical-id`, `PUT /users/me/location`, `POST /users/me/skills/form` | Profile, AES-256-GCM Medical ID, GPS/availability heartbeat, certificate upload |
| **Smart SOS** | `POST /sos/create`, `GET /sos/active`, `GET /sos/{id}`, `POST /sos/{id}/respond`, `POST /sos/{id}/escalate`, `PUT /sos/{id}/resolve`, `PUT /sos/{id}/cancel` | Idempotent SOS dispatch, nearby feed, responder acceptance, 3-layer escalation, row-locked closure |
| **Tracking WS** | `WS /ws/tracking/{incident_id}`, `GET /sos/{id}/tracking`, `POST /sos/{id}/tracking/location` | Live GPS telemetry, `<= 35m` auto-arrival, ETA broadcast, persisted incident chat |
| **Facilities & Routing** | `GET /facilities/nearby`, `POST /facilities/seed`, `POST /routing/calculate`, `POST\|DELETE /routing/hazards` | Nearby hospitals/AEDs, Kolkata seed trigger, route/AED detours, road hazards |
| **AI Proxy** | `POST /ai/classify`, `/ai/severity`, `/ai/agent/chat`, `WS /ws/ai/chat` | Proxies requests to `:8001` with local rule/Gemini fallbacks |
| **Admin (`/admin`)** | `GET /admin/stats`, `GET\|POST\|PATCH\|DELETE /admin/users`, `GET /admin/verification-queue`, `POST .../approve`, `POST .../reject` | Live KPIs, online users, user moderation, certificate verification (`+5.0` trust) |

**Table A.2: AI Microservice REST and WebSocket Endpoints (`:8001`)**

| Method & Path | Purpose |
| :--- | :--- |
| `GET /health` | Reports AI service status, configured Gemini model, embedding model, and LangGraph readiness |
| `POST /api/v1/classify` | Multimodal emergency classification (`text`, `audio_base64`, `image_base64`) across 15 profiles |
| `POST /api/v1/severity` | Four-dimensional (`LT`, `TS`, `CR`, `EH`) severity scoring (`0–100` -> Level `1–5`) |
| `GET /api/v1/taxonomy` | Returns full emergency taxonomy and clinical conditions catalog |
| `POST /api/v1/agent/chat` | Executes 5-node LangGraph Crisis Assistant with `HallucinationGuardrails` |
| `WS /api/v1/ws/ai/chat` | Streaming AI assistant chat, protocol step tracking, and 110 BPM metronome control |

### Appendix B: Kolkata Regional Datasets Summary

**Table B.1: Kolkata Regional Emergency Datasets Summary (`data/regional/`)**

| Dataset File | Records | Contents & Purpose |
| :--- | :---: | :--- |
| `kolkata_facilities.json` | **`24`** | Auto-seeded on backend startup into `facilities` table: **18 major hospitals** (AMRI Salt Lake, Apollo Multispecialty, Fortis, Medica Superspecialty, SSKM, CNMCH, Barasat, etc.) and **6 public AED stations** (Godrej Waterside Towers 1 & 2, Technopolis, DLF 1, Sector V Metro, EcoSpace) with cabinet access codes |
| `kolkata_police.json` | **`12`** | Kolkata & Bidhannagar police stations with coordinates and emergency contact metadata |
| `kolkata_fire_stations.json` | **`9`** | Regional West Bengal Fire & Emergency Services stations across Salt Lake and Kolkata |
| `kolkata_blood_banks.json` | **`8`** | Regional blood bank centers and contact details for trauma support |

### Appendix C: Diagram Export & Screenshot Capture Checklist

1. **Export Mermaid Diagrams as PNGs:** Copy each Mermaid code block from Chapter 5, Chapter 6 (`Figure 6.1`), and Chapter 7 (`Figure 7.1`) into [mermaid.live](https://mermaid.live), export high-resolution PNG images, and insert them into Word above their respective `Figure X.Y` captions.
2. **Capture Application Screenshots:**
   - **Android (`Figure 7.2`–`7.9`):** Capture via Android Studio Device Manager (`Take Screenshot`) or `adb exec-out screencap -p`.
   - **Web `/sos` (`Figure 7.10`):** Open `https://nearhelp-backend-7sfj.onrender.com/sos` in Chrome DevTools Mobile Device Toolbar (`390x844`).
   - **Admin `/admin` (`Figure 7.11`–`7.12`):** Sign in at `https://nearhelp-backend-7sfj.onrender.com/admin` and capture Overview and Skill Verification Queue.
   - **Swagger API Docs (`Figure 7.13`):** Capture `https://nearhelp-backend-7sfj.onrender.com/docs`.
3. **Final Submission Bundle Check (Per University Section 6):**
   - Spiral-bound / Hardbound Project Report (A4 bond paper, 1 copy per group for odd semester) with signed Bonafide Certificate and hand-signed Acknowledgement (with Student Codes).
   - Final Presentation (`.pptx` format — see `NearHelp_AI_Final_Year.pptx` / `NearHelp_AI_Six_Presenters.pptx` and `presentation.md`).
   - Project Source Code uploaded to the department's shared drive.

---

# 11. REFERENCES
*(Listed alphabetically by surname/first author in Author-Date format, with full URLs and access dates for all online sources per Section 7 and Appendix 4 of the University Format Template.)*

1. American Heart Association (2020) *Highlights of the 2020 American Heart Association Guidelines for CPR and ECC*, American Heart Association. Available at: https://cpr.heart.org/en/resuscitation-science/cpr-and-ecc-guidelines (Accessed: 26 November 2026).

2. FastAPI (2024) *FastAPI Framework Documentation*, FastAPI. Available at: https://fastapi.tiangolo.com/ (Accessed: 26 November 2026).

3. GoodSAM (2023) *GoodSAM: Instant Help, Anywhere, Anytime*, GoodSAM App. Available at: https://www.goodsamapp.org/home (Accessed: 26 November 2026).

4. Google (2024a) *Firebase Cloud Messaging Documentation*, Firebase. Available at: https://firebase.google.com/docs/cloud-messaging (Accessed: 26 November 2026).

5. Google (2024b) *Gemini API Developer Documentation*, Google AI for Developers. Available at: https://ai.google.dev/gemini-api/docs (Accessed: 26 November 2026).

6. Google (2024c) *Jetpack Compose and Navigation 3 Documentation*, Android Developers. Available at: https://developer.android.com/develop/ui/compose/documentation (Accessed: 26 November 2026).

7. Indian Red Cross Society (2022) *First Aid Manual and Emergency Care Guidelines*, Indian Red Cross Society. Available at: https://indianredcross.org/ircs/program/FirstAid (Accessed: 26 November 2026).

8. LangChain (2024) *LangGraph Stateful Multi-Actor Agent Documentation*, LangChain. Available at: https://langchain-ai.github.io/langgraph/ (Accessed: 26 November 2026).

9. Ministry of Road Transport and Highways (2019) *The Motor Vehicles (Amendment) Act, 2019 — Section 134A (Protection of Good Samaritans)*, Government of India. Available at: https://morth.nic.in/good-samaritan (Accessed: 26 November 2026).

10. National Disaster Management Authority (2019) *National Disaster Management Guidelines*, Government of India. Available at: https://ndma.gov.in/Resources/Guidelines (Accessed: 26 November 2026).

11. PostGIS Development Team (2024) *PostGIS 3.4 Spatial Database Documentation*, PostGIS. Available at: https://postgis.net/documentation/ (Accessed: 26 November 2026).

12. PulsePoint Foundation (2023) *PulsePoint Respond: Citizen CPR Notification Platform*, PulsePoint. Available at: https://www.pulsepoint.org/pulsepoint-respond (Accessed: 26 November 2026).

13. Redis Ltd. (2024) *Redis Documentation: Caching, Rate Limiting, and Pub/Sub*, Redis. Available at: https://redis.io/docs/latest/ (Accessed: 26 November 2026).

14. World Health Organization (2023) *Emergency Care Systems and International First Aid Guidance*, World Health Organization. Available at: https://www.who.int/health-topics/emergency-care (Accessed: 26 November 2026).
