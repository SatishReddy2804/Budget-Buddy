<div align="center">

# 💰 Budget Buddy

### **Your Money. Your Goals. Your Future.**

An AI-assisted personal finance, smart expense management, and career-wealth planning platform that helps individuals track spending, scan receipts, monitor budgets, and build structured income and wealth roadmaps through the integrated **PEACE** engine.

[![Live Demo](https://img.shields.io/badge/Live%20Demo-budgetbuddy6.netlify.app-10B981?style=for-the-badge&logo=netlify&logoColor=white)](https://budgetbuddy6.netlify.app)
[![Backend API](https://img.shields.io/badge/Backend%20API-Render-46E3B7?style=for-the-badge&logo=render&logoColor=black)](https://budget-buddy-a391.onrender.com/actuator/health)
[![GitHub Repository](https://img.shields.io/badge/GitHub-Budget--Buddy-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/SatishReddy2804/Budget-Buddy)
<br>
[![GitHub last commit](https://img.shields.io/github/last-commit/SatishReddy2804/Budget-Buddy?style=for-the-badge&color=3B82F6)](https://github.com/SatishReddy2804/Budget-Buddy/commits/main)
[![GitHub issues](https://img.shields.io/github/issues/SatishReddy2804/Budget-Buddy?style=for-the-badge&color=F59E0B)](https://github.com/SatishReddy2804/Budget-Buddy/issues)
[![GitHub stars](https://img.shields.io/github/stars/SatishReddy2804/Budget-Buddy?style=for-the-badge&color=EAB308)](https://github.com/SatishReddy2804/Budget-Buddy/stargazers)

<br>

[Live Application](https://budgetbuddy6.netlify.app) · [Backend Health](https://budget-buddy-a391.onrender.com/actuator/health) · [Repository](https://github.com/SatishReddy2804/Budget-Buddy) · [Documentation](#-documentation-and-project-reports)

</div>

---

## 📋 Project Overview

**Budget Buddy** is a full-stack personal finance and economic advancement platform built with **React**, **TypeScript**, **Spring Boot**, and **Supabase PostgreSQL**. It brings day-to-day expense tracking and long-term career and wealth planning together in a single, cohesive application.

Instead of treating budgeting in isolation from income growth, Budget Buddy pairs a **Smart Expense Manager** (receipt OCR, categorized transactions, monthly budget envelopes, spending analytics, and AI-assisted insights) with **PEACE** (*Personal Economic Advancement & Career Engine*) — a dedicated module inside Budget Buddy that helps both employed and unemployed users discover realistic income pathways, simulate compound wealth targets, and execute personalized daily schedules.

> **Educational Disclaimer:** Budget Buddy provides mathematical simulations and educational financial insights based on user-recorded data. It does not provide regulated financial, investment, tax, legal, or medical advice, nor does it guarantee income or investment returns.

---

## 🎯 Problem Statement

Many individuals struggle with personal financial progress due to fragmented tools and disconnected habits:

* **Unorganized daily spending:** Manual tracking is tedious, and paper or digital receipts frequently go unrecorded.
* **Limited spending visibility:** Without category breakdowns, merchant concentration tracking, and monthly trend reports, discretionary leaks remain hidden.
* **Disconnected goal planning:** Generic calculators rarely connect a user's current income, essential expenses, debts, and emergency runway to realistic timelines.
* **Lack of actionable guidance:** Raw numbers alone do not explain where spending can be optimized or how much additional monthly income is required.
* **Gap between finance and career execution:** Traditional expense trackers ignore skill gaps, available daily hours, and structured career milestones needed to increase earning capacity.

---

## 💡 Our Solution

| Challenge | Budget Buddy Solution | Module |
| :--- | :--- | :--- |
| Unorganized daily spending & paper bills | Receipt image upload with Tesseract OCR extraction, manual review/correction, and transaction ledger | **Smart Expense Manager & OCR** |
| Limited financial visibility | Category breakdowns, monthly income-vs-expense trends, top merchants, and CSV export | **Financial Analytics** |
| Overspending across categories | Monthly category budget envelopes with real-time utilization percentages and over-budget alerts | **Budget Management** |
| Need for clear financial guidance | Hybrid advisor combining deterministic backend analysis with optional OpenAI-compatible summaries | **AI Financial Advisor** |
| Unrealistic or vague wealth targets | Multi-scenario compound wealth simulator (0%, Conservative, Moderate, Ambitious) with shortfall math | **PEACE — Wealth Simulator** |
| Career stagnation & missed days | Personalized opportunity matching, 5-phase roadmaps, 7-task daily planner, and penalty-free rescheduling | **PEACE — Career & Planner** |

---

## ✨ Key Features

### Personal Finance & Expense Tracking
* **Transaction Ledger (`Implemented`):** Create, edit, delete, search, and filter income and expense entries by type, category, date range, and merchant with pagination.
* **Custom & Default Categories (`Implemented`):** Ships with 11 global default categories and supports user-scoped custom category creation (`POST /api/v1/categories`).
* **Authenticated CSV Export (`Implemented`):** Downloads filtered transaction history as CSV via authenticated `Blob` requests with JWT authorization headers.

### Budget Planning & Financial Analytics
* **Monthly Category Budgets (`Implemented`):** Create and manage monthly spending limits per category with automatic calculation of actual spent, remaining balance, percentage used, and over-budget flags.
* **Spending Summary & Trends (`Implemented`):** Aggregates multi-month income, expenses, net savings, savings rate, category distribution, and top 5 merchants strictly from persisted database records.

### AI-Assisted Financial Insights
* **Hybrid Financial Advisor (`Implemented`):** Computes verified metrics (savings rate, top category, merchant concentration, budget overruns, emergency runway, and debt obligations) on the backend. When `AI_PROVIDER=openai` and a valid `AI_API_KEY` are configured server-side, it generates concise natural-language summaries; otherwise, it transparently reports `DETERMINISTIC_ANALYSIS` or `AI_UNAVAILABLE_FALLBACK`.

### Receipt Management & OCR
* **Tesseract OCR & Manual Review (`Implemented`):** Validates uploaded receipt images (`JPEG`, `PNG`, `WEBP`) via magic-byte signatures, detects potential duplicates via SHA-256 file hashing and merchant/date/amount matching, preprocesses images (grayscale + resize), and extracts merchant, date, currency, payment method, line items, subtotal, tax, and total via Tess4J. If OCR fails or Tesseract is unavailable on the host, it honestly marks `ocrStatus = FAILED` without fabricating text and allows full manual entry.

### PEACE — Personal Economic Advancement & Career Engine
* **Personalized Opportunity Discovery (`Implemented`):** Evaluates 13 income-stream categories against the user's saved skills, learning goals, daily available hours, savings, work preference, and risk tolerance, displaying suitability scores, matched/missing skills, estimated net profit ranges, and clear `ESTIMATED_MODEL` labels.
* **Deterministic Wealth Simulator (`Implemented`):** Models Zero Growth (0%), Conservative (5%), Moderate (8%), and Ambitious (11%) illustrative scenarios with editable return rates, business revenue/expense/profit separation, emergency reserve gaps, negative cash-flow detection, and compound sensitivity analysis.
* **Structured Career Roadmaps (`Implemented`):** Generates 5-phase milestone roadmaps from selected opportunities with interactive milestone completion toggling and pause/resume state management.
* **Adaptive Daily Planner & Compassionate Rescheduling (`Implemented`):** Schedules 7 structured PEACE tasks (`MORNING_FOCUS`, `SKILL_LEARNING`, `INCOME_TASK`, `CLIENT_OUTREACH`, `SAVINGS_ACTION`, `HEALTH_ACTION`, `REVIEW_TASK`) scaled to the user's saved `dailyAvailableHours`. Missed or emergency days preserve completed tasks, prevent duplicate pending records, and reschedule across upcoming days respecting daily capacity.
* **Location Intelligence & Progress Analytics (`Implemented`):** Compares itemized living costs and net monthly savings across Remote, Eluru, Vijayawada, Visakhapatnam, Hyderabad, Bengaluru, and Chennai, alongside a 90-day activity heatmap and streak tracker.

### Authentication, Security & Localization
* **JWT Auth & Refresh Token Rotation (`Implemented`):** Stateless JWT access tokens with BCrypt password hashing, refresh-token rotation and revocation, password change, JSON data export, and account deletion (including receipt file cleanup).
* **Multilingual & Theme Support (`Implemented`):** Client-side localization across 8 languages (`en`, `te`, `hi`, `ta`, `kn`, `ml`, `mr`, `bn`) via `i18next` and light/dark/system theme persistence.

---

## 🧩 Module-by-Module Explanation

1. **Expense Management (`expense` module):** Handles `Transaction`, `ExpenseCategory`, and `Budget` entities. Users record transactions manually or from scanned receipts, organize them under default or custom categories, and monitor monthly category envelopes.
2. **Financial Analytics (`ReportService` & `AnalyticsService`):** `ReportService` aggregates persisted transactions into monthly trends, category shares, and merchant totals; `AnalyticsService` builds 90-day task completion heatmaps, completion rates, streaks, and rescheduling logs.
3. **AI and Intelligent Insights (`ai` module):** `AiAdvisorService` reads only the authenticated user's backend-calculated spending summary, active monthly budgets, and `FinancialProfile`. It never fabricates transactions and explicitly separates live LLM summaries from deterministic rule-based insights.
4. **Goal Planning (`FinancialProfile` & `WealthSimulationEngine`):** Captures income, savings, essential expenses, debts, target wealth, and target duration during onboarding, then computes feasibility status (`REALISTIC`, `AMBITIOUS`, `VERY_AMBITIOUS`, `NOT_REALISTIC_WITH_CURRENT_INPUTS`), monthly shortfalls, and yearly milestones.
5. **PEACE — Personal Economic Advancement & Career Engine (`peace` module):** A dedicated module inside Budget Buddy comprising `OpportunityService`, `RoadmapService`, `PlannerService`, `PendingTaskService`, `AdaptiveSchedulingEngine`, `WealthSimulationEngine`, and `LocationIntelligenceEngine`.
6. **Receipt Upload and OCR (`ReceiptService`, `TesseractOcrService`, `ReceiptExtractionEngine`):** Enforces a 15 MB upload limit, verifies file magic bytes (rejecting unsupported PDFs explicitly), stores files under `UPLOAD_DIR` with UUID filenames and path-traversal checks, computes SHA-256 hashes for duplicate warnings, runs Tess4J OCR, and exposes authenticated download/delete endpoints (`/api/v1/receipts/{id}/file`).

---

## 🛠️ Technology Stack

### Badges

**Frontend & UI**  
![React](https://img.shields.io/badge/React-18.3.1-61DAFB?style=for-the-badge&logo=react&logoColor=black)
![TypeScript](https://img.shields.io/badge/TypeScript-5.7.2-3178C6?style=for-the-badge&logo=typescript&logoColor=white)
![Vite](https://img.shields.io/badge/Vite-6.0.3-646CFF?style=for-the-badge&logo=vite&logoColor=white)
![Tailwind CSS](https://img.shields.io/badge/Tailwind%20CSS-3.4.16-06B6D4?style=for-the-badge&logo=tailwindcss&logoColor=white)
![React Router](https://img.shields.io/badge/React%20Router-6.28.0-CA4245?style=for-the-badge&logo=reactrouter&logoColor=white)

**Backend, Security & Processing**  
![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.4-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring%20Security-JWT%200.12.6-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.9.9-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)

**Database, DevOps & Cloud**  
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Supabase](https://img.shields.io/badge/Supabase-Session%20Pooler-3ECF8E?style=for-the-badge&logo=supabase&logoColor=black)
![Flyway](https://img.shields.io/badge/Flyway-Migrations-CC0200?style=for-the-badge&logo=flyway&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Multi--Stage-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Netlify](https://img.shields.io/badge/Netlify-Frontend-00C7B7?style=for-the-badge&logo=netlify&logoColor=black)
![Render](https://img.shields.io/badge/Render-Backend-46E3B7?style=for-the-badge&logo=render&logoColor=black)

### Technology Reference Table

| Category | Technology | Verified Version | Purpose |
| :--- | :--- | :--- | :--- |
| Frontend | React | `18.3.1` | Component-based single-page user interface |
| Frontend | TypeScript | `5.7.2` | Static type checking across UI, stores, and API DTOs |
| Build Tool | Vite | `6.0.3` | Fast development server and production bundler |
| Styling | Tailwind CSS | `3.4.16` | Utility-first responsive UI and dark mode styling |
| State & Data | Zustand / TanStack Query | `5.0.2` / `5.62.0` | Client auth/theme state and server-state caching |
| Forms & Charts | React Hook Form / Zod / Recharts | `7.54.0` / `3.24.1` / `2.15.0` | Form validation and interactive financial charts |
| Localization | i18next / react-i18next | `24.2.0` / `15.2.0` | Multi-language UI across 8 languages |
| Backend | Java | `17` | Core backend runtime |
| Backend | Spring Boot | `3.3.4` | REST APIs, JPA, Security, Validation, Actuator |
| Security | JJWT (`io.jsonwebtoken`) | `0.12.6` | Stateless JWT token generation and verification |
| OCR | Tess4J (Tesseract OCR) | `5.12.0` | Receipt image text extraction (`tesseract-ocr` in Docker) |
| API Docs | SpringDoc OpenAPI | `2.6.0` | Swagger UI and OpenAPI 3 specification |
| Mapping | MapStruct / Lombok | `1.5.5.Final` / `1.18.34` | Boilerplate reduction and DTO mapping |
| Database | PostgreSQL (Supabase) | `16` (Docker / Supabase) | Production relational database via JDBC Session Pooler |
| Migrations | Flyway (`flyway-database-postgresql`) | Managed by Spring Boot `3.3.4` | Versioned schema migrations (`V1`–`V3`) |
| Dev/Test DB | H2 Database | Managed by Spring Boot `3.3.4` | In-memory PostgreSQL-mode database for local dev and tests |
| Testing | JUnit 5 / Vitest | Boot `3.3.4` / `2.1.8` | Backend unit/integration tests and frontend store tests |

---

## 🏗️ System Architecture

```mermaid
flowchart TD
    U[User Browser] -->|HTTPS| NETLIFY[Netlify CDN: React + TypeScript + Vite SPA]
    NETLIFY -->|REST JSON + Bearer JWT| API[Render Docker Web Service: Spring Boot 3.3.4]

    subgraph BE[Spring Boot Modular Backend]
        SEC[Spring Security + JWT Filter]
        EXP[Expense, Budget & Report Services]
        OCR[ReceiptService + Tess4J OCR + Extraction Engine]
        PEACE[PEACE Engine: Opportunities, Wealth, Planner, Locations]
        AI[AiAdvisorService: Deterministic + Optional OpenAI]
        SEC --> EXP
        SEC --> OCR
        SEC --> PEACE
        SEC --> AI
    end

    API --> SEC
    EXP -->|JDBC Pool| DB[(Supabase PostgreSQL via Session Pooler)]
    PEACE -->|JDBC Pool| DB
    OCR -->|Metadata| DB
    OCR -->|Files| DISK[(Persistent Upload Disk: /var/data/uploads)]
    AI -.->|Optional HTTPS when AI_API_KEY set| LLM[OpenAI-Compatible API]
```

---

## 🔄 Application Workflow

```mermaid
flowchart TD
    A[Landing Page] --> B[Register or Login]
    B --> C{Onboarding Completed?}
    C -- No --> D[Onboarding Wizard: Profile & Financial Goals]
    D --> E[Main Dashboard]
    C -- Yes --> E

    E --> F[PEACE Wealth Engine]
    E --> G[Smart Expense Manager]

    F --> F1[Opportunity Discovery]
    F1 --> F2[5-Phase Career Roadmap]
    F2 --> F3[7-Task Daily Planner & Rescheduling]
    F --> F4[Wealth Simulator & Location Comparison]
    F3 --> F5[90-Day Progress Analytics]

    G --> G1[Receipt Scanner & OCR Review]
    G1 --> G2[Transactions & CSV Export]
    G --> G3[Monthly Category Budgets]
    G2 --> G4[Spending Reports & AI Advisor]
    G3 --> G4
```

---

## 🗄️ Database Architecture

Database schemas are managed cleanly by **Flyway** (`V1__init_schema.sql`, `V2__seed_data.sql`, `V3__audit_enhancements.sql`) with Hibernate `ddl-auto: validate` in production.

### Core Tables
* **Identity & Profiles:** `users`, `refresh_tokens`, `user_profiles`, `financial_profiles`, `notifications`
* **PEACE Engine:** `opportunities`, `career_roadmaps`, `roadmap_milestones`, `daily_plans`, `tasks`, `pending_tasks`, `rescheduling_history`
* **Expense & Receipt Module:** `expense_categories`, `receipts`, `receipt_line_items`, `transactions`, `budgets`

```mermaid
erDiagram
    users ||--o{ refresh_tokens : holds
    users ||--|| user_profiles : has
    users ||--|| financial_profiles : has
    users ||--o{ career_roadmaps : owns
    users ||--o{ daily_plans : schedules
    users ||--o{ tasks : executes
    users ||--o{ pending_tasks : tracks
    users ||--o{ rescheduling_history : logs
    users ||--o{ receipts : uploads
    users ||--o{ transactions : records
    users ||--o{ budgets : sets
    users ||--o{ notifications : receives

    career_roadmaps ||--o{ roadmap_milestones : contains
    daily_plans ||--o{ tasks : includes
    tasks ||--o{ pending_tasks : deferred_as
    receipts ||--o{ receipt_line_items : parses
    receipts ||--o{ transactions : linked_to
    expense_categories ||--o{ transactions : categorizes
    expense_categories ||--o{ budgets : limits
```

---

## 🔌 API Architecture

All endpoints below are verified directly from the Spring Boot controllers under `/api/v1` (plus `/actuator/health` for health checks).

| Module | HTTP Method | Endpoint | Purpose |
| :--- | :--- | :--- | :--- |
| **Authentication** | `POST` | `/api/v1/auth/register` | Register a new user account and issue tokens |
| **Authentication** | `POST` | `/api/v1/auth/login` | Authenticate credentials and issue JWT + refresh token |
| **Authentication** | `POST` | `/api/v1/auth/refresh-token` | Rotate refresh token and issue new access JWT |
| **Authentication** | `POST` | `/api/v1/auth/logout` | Revoke active user refresh tokens |
| **User & Profile** | `GET` | `/api/v1/users/me` | Fetch authenticated user summary and onboarding status |
| **User & Profile** | `GET`, `POST` | `/api/v1/users/profile` | Get or save career/skills/availability profile |
| **User & Profile** | `GET`, `POST` | `/api/v1/users/financial-profile` | Get or save income, savings, expenses, debts, and wealth target |
| **User & Profile** | `PUT` | `/api/v1/users/change-password`, `/api/v1/users/preferences` | Update password, language, or theme preference |
| **User & Profile** | `GET`, `DELETE` | `/api/v1/users/export`, `/api/v1/users/account` | Export user data as JSON or delete account + uploaded files |
| **PEACE Core** | `GET` | `/api/v1/peace/overview` | Fetch profile, financial profile, and baseline wealth simulation |
| **PEACE Core** | `POST` | `/api/v1/peace/simulate` | Run multi-scenario deterministic wealth simulation |
| **PEACE Core** | `GET` | `/api/v1/peace/locations` | Compare living costs and estimated net savings across cities |
| **Opportunities** | `GET` | `/api/v1/opportunities`, `/api/v1/opportunities/{id}` | Personalized ranked opportunities or single opportunity details |
| **Roadmaps** | `GET`, `POST`, `PATCH` | `/api/v1/roadmaps/active`, `/select-opportunity/{id}`, `/milestones/{id}/toggle`, `/{id}/status` | Manage active 5-phase career roadmap and milestones |
| **Daily Planner** | `GET`, `POST` | `/api/v1/plans/daily`, `/tasks`, `/tasks/{id}/toggle`, `/missed-day`, `/calendar` | Generate daily plan, toggle tasks, reschedule missed days, calendar view |
| **Pending Tasks** | `GET`, `POST` | `/api/v1/pending-tasks`, `/{id}/resolve`, `/{id}/carry-forward` | List, resolve, or carry forward deferred tasks |
| **Analytics** | `GET` | `/api/v1/analytics/progress` | Fetch 90-day heatmap, completion rates, and streaks |
| **Categories** | `GET`, `POST` | `/api/v1/categories` | List available categories or create custom user category |
| **Receipts** | `POST`, `GET`, `DELETE` | `/api/v1/receipts/upload`, `/{id}`, `/{id}/file` | Upload/OCR receipt image, fetch metadata, download/delete image |
| **Transactions** | `GET`, `POST`, `PUT`, `DELETE` | `/api/v1/transactions`, `/{id}`, `/export/csv` | CRUD, search/filter/paginate transactions, and export CSV |
| **Budgets & Reports** | `GET`, `POST`, `DELETE` | `/api/v1/budgets`, `/{id}`, `/api/v1/reports/summary` | Manage monthly category budgets and retrieve spending summary |
| **AI Advisor** | `GET` | `/api/v1/ai/financial-insights`, `/api/v1/ai/task-advice` | Generate educational spending insights or task execution advice |
| **Notifications** | `GET`, `PUT` | `/api/v1/notifications`, `/{id}/read`, `/read-all` | List and mark user notifications as read |

---

## 📁 Project Structure

```text
Budget-Buddy/
├── .github/workflows/
│   └── ci.yml                          # GitHub Actions CI (Frontend test/build + Backend test/Docker)
├── backend/
│   ├── src/main/java/com/budgetbuddy/platform/
│   │   ├── ai/                         # Hybrid AI Financial Advisor
│   │   ├── common/                     # ApiResponse, PageResponse, Exceptions, DataInitializer, StartupLogger
│   │   ├── expense/                    # Transactions, Budgets, Categories, Reports, Receipts & Tess4J OCR
│   │   ├── notification/               # User notification endpoints
│   │   ├── peace/                      # Opportunity, Roadmap, Planner, Wealth, Location, Analytics engines
│   │   ├── security/                   # SecurityConfig, JwtTokenProvider, JwtAuthenticationFilter
│   │   └── user/                       # Auth, UserProfile, FinancialProfile, Export & Account Deletion
│   ├── src/main/resources/
│   │   ├── application.yml             # Shared base config
│   │   ├── application-dev.yml         # Local H2 (PostgreSQL mode) dev config
│   │   ├── application-prod.yml        # Supabase PostgreSQL + Flyway production config
│   │   └── db/migration/               # V1__init_schema.sql, V2__seed_data.sql, V3__audit_enhancements.sql
│   ├── src/test/java/                  # JUnit 5 unit & integration tests
│   ├── Dockerfile                      # Multi-stage Maven (Java 17) + Tesseract OCR runtime
│   └── pom.xml
├── frontend/
│   ├── public/
│   │   ├── _redirects                  # Netlify SPA fallback rule
│   │   └── vite.svg
│   ├── src/
│   │   ├── api/client.ts               # Typed Axios client + JWT interceptor + refresh rotation
│   │   ├── components/                 # Navbar, Sidebar, ProtectedRoute, Footer, UI controls
│   │   ├── features/                   # Auth, Onboarding, Dashboard, PEACE views, Expense & OCR views, Settings
│   │   ├── i18n/                       # 8-language localization setup
│   │   ├── store/                      # Zustand auth & toast stores
│   │   └── types/                      # TypeScript interfaces
│   ├── .env.example
│   ├── netlify.toml
│   ├── package.json
│   └── vite.config.ts
├── docker-compose.yml                  # Local PostgreSQL 16 + Backend + Frontend stack
├── netlify.toml                        # Root Netlify monorepo build config
├── render.yaml                         # Render Docker Web Service blueprint
└── README.md
```

---

## 💻 Installation and Local Setup

### Prerequisites
* **Java JDK 17**
* **Apache Maven 3.9+**
* **Node.js 20+** and **npm**
* *(Optional)* **Docker & Docker Compose** for running with PostgreSQL locally

### 1. Clone the Repository
```bash
git clone https://github.com/SatishReddy2804/Budget-Buddy.git
cd Budget-Buddy
```

### 2. Backend Setup (Local Dev with H2 PostgreSQL Mode)
By default, the `dev` profile runs an in-memory H2 database in `MODE=PostgreSQL`, so you can boot immediately without external credentials:
```bash
cd backend
mvn spring-boot:run
```
* **API Base URL:** `http://localhost:8080/api/v1`
* **Swagger UI:** `http://localhost:8080/swagger-ui.html`
* **H2 Console:** `http://localhost:8080/h2-console` (`jdbc:h2:mem:budgetbuddy`)

### 3. Frontend Setup
```bash
cd frontend
npm install
```
Create `frontend/.env.local` if you want to point explicitly to a custom backend URL (defaults to `http://localhost:8080/api/v1` in dev):
```env
VITE_API_URL=http://localhost:8080
```
Start the Vite dev server:
```bash
npm run dev
```
* **Local Frontend:** `http://localhost:5173`

### 4. Local Full-Stack with Docker Compose (PostgreSQL 16 + Backend + Frontend)
```bash
docker compose up --build
```
* **Frontend:** `http://localhost:3000`
* **Backend:** `http://localhost:8080/api/v1`

---

## ☁️ Production Deployment

| Component | Platform | Deployment Method | Live / Target Endpoint |
| :--- | :--- | :--- | :--- |
| **Frontend** | Netlify | React + Vite static SPA (`base: frontend`, `publish: dist`) | [https://budgetbuddy6.netlify.app](https://budgetbuddy6.netlify.app) |
| **Backend** | Render | Docker Web Service (`./backend/Dockerfile`, Java 17) | [https://budget-buddy-a391.onrender.com](https://budget-buddy-a391.onrender.com) |
| **Database** | Supabase | Managed PostgreSQL via Session Pooler JDBC + Flyway | External managed service |
| **Source Control** | GitHub | `SatishReddy2804/Budget-Buddy` (`main` branch) | [Repository](https://github.com/SatishReddy2804/Budget-Buddy) |

### How It Connects
1. Users access the React SPA hosted on **Netlify**.
2. The frontend sends HTTPS requests (with `Authorization: Bearer <token>`) to the **Render** backend URL configured via `VITE_API_URL`.
3. The Spring Boot backend connects securely (`sslmode=require`) to **Supabase PostgreSQL** via the **Session Pooler** using server-side Render environment variables, initializes/validates schema migrations via **Flyway**, and stores uploaded receipt images on the Render persistent disk (`/var/data/uploads`).

---

## 🔐 Environment Variables

### Frontend (Netlify)
| Variable | Application | Purpose | Sensitive? |
| :--- | :--- | :--- | :---: |
| `VITE_API_URL` | Frontend | Public URL of the Render backend (`https://budget-buddy-a391.onrender.com`) | No |

### Backend (Render)
| Variable | Application | Purpose | Sensitive? |
| :--- | :--- | :--- | :---: |
| `SPRING_PROFILES_ACTIVE` | Backend | Activates `prod` profile (`application-prod.yml`) | No |
| `PORT` | Backend | Port assigned by Render (default `10000`) | No |
| `SUPABASE_DB_HOST` | Backend | Supabase Session Pooler hostname | No |
| `SUPABASE_DB_PORT` | Backend | Supabase Session Pooler port (`5432`) | No |
| `SUPABASE_DB_NAME` | Backend | Supabase database name (`postgres`) | No |
| `SUPABASE_DB_USER` | Backend | Supabase Session Pooler user (`postgres.<project-ref>`) | **Yes** |
| `SUPABASE_DB_PASSWORD` | Backend | Supabase PostgreSQL password | **Yes** |
| `SUPABASE_DB_SSLMODE` | Backend | Enforces TLS (`require`) | No |
| `JWT_SECRET` | Backend | Cryptographic HMAC signing secret (32+ bytes; fail-fast in `prod` if weak/missing) | **Yes** |
| `UPLOAD_DIR` | Backend | Persistent disk mount path (`/var/data/uploads`) | No |
| `CORS_ALLOWED_ORIGINS` | Backend | Allowed Netlify origin (`https://budgetbuddy6.netlify.app`) | No |
| `AI_PROVIDER` | Backend | `fallback` (deterministic) or `openai` | No |
| `AI_API_KEY` | Backend | Optional OpenAI-compatible API key | **Yes** |
| `AI_MODEL` | Backend | Model identifier (default `gpt-4o-mini`) | No |

> **Security Reminder:** Never place `SUPABASE_DB_*`, `JWT_SECRET`, or `AI_API_KEY` in Netlify environment variables or commit `.env` files to Git.

---

## 🧪 Testing and Quality Assurance

* **Backend Testing (`JUnit 5`, `Mockito`, `Spring Boot Test`):**
  * `BudgetBuddyIntegrationTest` — Cross-user data isolation, refresh-token rotation and revoked-token rejection, PDF rejection, invalid image signature rejection, and honest `FAILED` OCR handling.
  * `FlywayPostgreSqlMigrationTest` — Executes `V1`, `V2`, and `V3` Flyway migrations in H2 `MODE=PostgreSQL` and verifies seeded categories and opportunities.
  * `AdaptiveSchedulingEngineTest` — Verifies user `dailyAvailableHours` scaling, duplicate `PendingTask` prevention, and completed task preservation.
  * `WealthSimulationEngineTest` — Verifies compound scenarios, zero-growth math, negative cash-flow detection, and business profit separation.
  * `ReceiptExtractionEngineTest` & `SecurityAndAuthTest` — Verifies receipt parsing, BCrypt hashing, and `JwtTokenProvider` production fail-fast checks.
  * **Latest Verified Run:** `mvn clean package` passed (`17 / 17` tests, `0` failures, `0` errors).
* **Frontend Testing (`Vitest`, `React Testing Library`):**
  * `useAuthStore.test.ts` — Verifies auth store login/logout state, `localStorage` persistence, and theme updates.
  * **Latest Verified Run:** `npm test` passed (`4 / 4` tests) and `npm run build` (`tsc && vite build`) succeeded with `0` errors.
* **Note:** Docker image builds (`docker build`) were not executed locally because the Docker CLI is not installed on the local Windows build host.

---

## 📚 Documentation and Project Reports

| Document | Description |
| :--- | :--- |
| [Budget Buddy Completion Audit](./BUDGET_BUDDY_COMPLETION_AUDIT.md) | Codebase audit, functionality review, and gap findings |
| [Final Completion Report](./BUDGET_BUDDY_FINAL_COMPLETION_REPORT.md) | Summary of implemented security, OCR, PEACE, AI, and expense fixes |
| [Final Deployment Audit](./BUDGET_BUDDY_FINAL_DEPLOYMENT_AUDIT.md) | Production deployment and Supabase configuration audit |
| [Production Deployment Report](./BUDGET_BUDDY_PRODUCTION_DEPLOYMENT_REPORT.md) | PostgreSQL migration, build results, and deployment status |
| [Production Environment Variables](./BUDGET_BUDDY_PRODUCTION_ENVIRONMENT_VARIABLES.md) | Complete Render and Netlify environment variable reference |
| [Supabase Setup Guide](./SUPABASE_SETUP_GUIDE.md) | Step-by-step Supabase PostgreSQL & Session Pooler setup |
| [Render Backend Deployment Guide](./RENDER_BACKEND_DEPLOYMENT_GUIDE.md) | Render Docker Web Service deployment instructions |
| [Render Environment Variables](./RENDER_ENVIRONMENT_VARIABLES.md) | Render backend configuration reference |
| [Netlify Frontend Deployment Guide](./NETLIFY_FRONTEND_DEPLOYMENT_GUIDE.md) | Netlify SPA build and CORS integration guide |
| [Netlify Environment Variables](./NETLIFY_ENVIRONMENT_VARIABLES.md) | Netlify frontend configuration reference |

---

## 📌 Repository Activity

* [Bug fixes](https://github.com/SatishReddy2804/Budget-Buddy/commit/a95561535316b5abcda31b68d5d94e8c857bae03)
* [Full codebase audit and security/OCR/PEACE/AI fixes](https://github.com/SatishReddy2804/Budget-Buddy/commit/295234346411e0f1d8fb95c3afe2b978b727299a)
* [PostgreSQL migration and production deployment configuration](https://github.com/SatishReddy2804/Budget-Buddy/commit/cde36d15e934573623266bc1080bfc0502fbbd5)
* [Production database and deployment configuration](https://github.com/SatishReddy2804/Budget-Buddy/commit/a2858e92f5f737d305296d01a319ec79915ad05)

---

## 🔒 Security

* **Authentication & Passwords:** Stateless JWT access tokens (`JJWT 0.12.6`), BCrypt password hashing, and refresh-token rotation with database revocation.
* **Production Secret Enforcement:** `JwtTokenProvider` fails fast in `prod` if `JWT_SECRET` is empty, short, or matches the development placeholder.
* **User Data Isolation:** All user-owned resources (transactions, budgets, receipts, roadmaps, tasks, pending tasks, notifications) enforce server-side ownership checks using the authenticated `UserPrincipal`.
* **File Upload Security:** Receipt uploads validate file size (15 MB max), verify actual file magic bytes (`JPEG`/`PNG`/`WEBP`), reject unsupported PDFs explicitly, use UUID filenames with path-traversal protection, and clean up stored files on deletion.
* **CORS & Error Handling:** Configurable origin allowlist via `CORS_ALLOWED_ORIGINS` and sanitized error responses in production (`include-stacktrace: never`).

> **Security Warning:** Never commit `.env` files, database passwords, JWT secrets, or private API credentials to version control.

---

## 🚀 Future Enhancements (Planned)

* **Supabase Storage Integration:** Move uploaded receipt images from Render persistent disk (`/var/data/uploads`) to private Supabase Storage buckets with backend-mediated signed URLs.
* **PDF Receipt Rendering:** Add Apache PDFBox rendering so multi-page PDF receipts can be processed through OCR rather than rejected.
* **Automated E2E Browser Suite:** Add Playwright end-to-end tests against a live PostgreSQL instance in CI.

---

## 🤝 Contributing

Contributions are welcome:

1. Fork the repository.
2. Create a feature branch (`git checkout -b feature/your-feature`).
3. Make your changes and run backend (`mvn test`) and frontend (`npm test`) checks.
4. Submit a pull request describing the change and verification steps.

---

## 📄 License

No `LICENSE` file is currently provided in this repository. All rights remain with the repository owner unless a license is added.

---

<div align="center">

**Budget Buddy** — *Your Money. Your Goals. Your Future.*

[Launch Live App](https://budgetbuddy6.netlify.app) · [View on GitHub](https://github.com/SatishReddy2804/Budget-Buddy)

</div>
