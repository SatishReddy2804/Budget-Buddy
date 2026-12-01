<div align="center">

# Budget Buddy

### Your Money. Your Goals. Your Future.

**An AI-assisted personal finance and wealth-building platform** for tracking income and expenses, understanding spending behaviour, planning financial goals, and building practical career-growth roadmaps.

[![Live Demo](https://img.shields.io/badge/Live%20Demo-Open%20Application-16A34A?style=for-the-badge&logo=netlify&logoColor=white)](https://budgetbuddy6.netlify.app)
[![GitHub Repository](https://img.shields.io/badge/GitHub-Repository-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/SatishReddy2804/Budget-Buddy)
[![Backend](https://img.shields.io/badge/Backend-Render-46E3B7?style=for-the-badge&logo=render&logoColor=black)](https://budget-buddy-a391.onrender.com)

[![React](https://img.shields.io/badge/React-18.3.1-61DAFB?style=for-the-badge&logo=react&logoColor=black)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.7.x-3178C6?style=for-the-badge&logo=typescript&logoColor=white)](https://www.typescriptlang.org/)
[![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.java.com/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.4-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Docker](https://img.shields.io/badge/Docker-Containerized-2496ED?style=for-the-badge&logo=docker&logoColor=white)](https://www.docker.com/)

</div>

---

## Table of Contents

- [Overview](#-overview)
- [Problem Statement](#-problem-statement)
- [Our Solution](#-our-solution)
- [Key Features](#-key-features)
- [Platform Modules](#-platform-modules)
- [Technology Stack](#-technology-stack)
- [System Architecture](#-system-architecture)
- [Application Workflow](#-application-workflow)
- [Database Architecture](#-database-architecture)
- [API Reference](#-api-reference)
- [Project Structure](#-project-structure)
- [Local Installation](#-local-installation-and-setup)
- [Production Deployment](#-production-deployment)
- [Environment Variables](#-environment-variables)
- [Testing and Quality Assurance](#-testing-and-quality-assurance)
- [Project Documentation](#-project-documentation)
- [Engineering References](#-engineering-references)
- [Security](#-security-considerations)
- [Future Enhancements](#-future-enhancements)
- [Contributing](#-contributing)
- [License](#-license)

---

## 💡 Overview

Budget Buddy brings everyday money management and longer-term financial development into one application. It provides tools to record transactions, organise spending into categories, set budgets, review financial summaries, and receive data-based suggestions.

The platform also includes **PEACE — Personal Economic Advancement & Career Engine**. PEACE extends the experience beyond expense tracking with career roadmaps, daily plans, opportunity discovery, progress analytics, location comparisons, and wealth simulations.

Budget Buddy is designed for people who want a clearer picture of their current finances while taking practical steps towards future goals.

### At a glance

| Area | What the platform provides |
|---|---|
| Personal finance | Income and expense transaction management |
| Budgeting | Monthly budget envelopes and over-budget indicators |
| Financial visibility | Spending summaries, category breakdowns, and merchant insights |
| Intelligent guidance | Deterministic financial analysis with an optional external AI-provider path |
| Receipt processing | Image upload, OCR extraction, and reviewable parsed receipt data |
| Career and growth planning | PEACE roadmaps, daily tasks, opportunity discovery, and progress tracking |
| Application foundation | React frontend, Spring Boot REST API, authentication, and relational persistence |

## 🎯 Problem Statement

Managing money is difficult when financial information is scattered across notes, spreadsheets, and separate applications. People may record purchases without understanding where their money goes, set budgets without monitoring them, or have savings goals without a practical plan.

Career development can also feel disconnected from financial planning. Users may need to compare opportunities, organise daily actions, and monitor progress alongside their financial position.

Budget Buddy addresses these related needs through a unified set of personal-finance and development tools.

## ✨ Our Solution

| Common challenge | Budget Buddy capability |
|---|---|
| Transactions are difficult to organise | Record income and expenses with categories, dates, and merchant details |
| Spending patterns are hard to understand | Review financial summaries, category breakdowns, and merchant concentration |
| Monthly limits are easy to lose track of | Create budgets and identify categories that exceed their limits |
| Manually entering receipt details takes time | Upload supported receipt images and extract text for review |
| Financial information does not always lead to action | Generate observations and recommended actions from recorded financial data |
| Career goals are difficult to break into daily work | Use PEACE roadmaps, daily plans, task tracking, and progress analytics |
| Opportunities can be difficult to compare | Explore opportunities and compare location-related financial considerations |

## 🚀 Key Features

The following capabilities are represented in the supplied repository source code. Availability of optional provider-backed behaviour depends on configuration.

### Personal Finance Management
- User registration, login, logout, and refresh-token endpoints.
- Personal profile and financial profile management.
- Account preferences and password-change workflow.
- User data export and account deletion endpoints.

### Expense and Budget Management
- Create, view, update, and delete transactions.
- Support for income and expense transaction types.
- Expense categories and category creation.
- Monthly budget creation, listing, and deletion.
- Spending summaries and CSV transaction export.

### Financial Analytics and Intelligent Insights
- Spending summaries based on recent transaction history.
- Category-level spending breakdowns.
- Merchant-level spending observations.
- Savings-rate and emergency-fund runway observations when the required profile information exists.
- Budget-overrun observations and recommended actions.
- Deterministic analysis is available as the fallback mode. The backend also contains an optional external AI-provider request path when configured.

### PEACE Career and Wealth-Growth Tools
- Career and opportunity discovery.
- Opportunity selection and career roadmap creation.
- Roadmap milestone tracking and status updates.
- Daily plans, calendar tasks, and task completion tracking.
- Missed-day handling and pending-task carry-forward.
- Progress analytics.
- Wealth simulation and location comparison.

### Receipt Upload and OCR
- Upload receipt images through a multipart API.
- OCR processing through Tess4J/Tesseract.
- Extraction of receipt fields such as merchant, date, totals, payment method, and line items where detectable.
- Parsed receipt review and receipt-file retrieval.
- Invalid or unreadable uploads can return a failed OCR status rather than fabricated receipt information.

### User Experience
- Responsive React application structure.
- Protected routes for authenticated areas.
- Light/dark theme control.
- Language selection and internationalisation setup.
- Toast notifications and shared UI components.

---

## 🧩 Platform Modules

### 1. Expense Management

The expense module provides the core transaction workflow. Users can record income and expenses, associate transactions with categories, and review or update their transaction history.

The backend exposes transaction operations under `/api/v1/transactions`. It also supports CSV export. Category management is provided separately through `/api/v1/categories`.

**Practical value:** users can keep transaction records organised and use them as the foundation for budgets and financial analysis.

### 2. Budget Management

Users can create monthly budget records and retrieve their current budget information. The service calculates budget status and exposes over-budget information used by the financial insights workflow.

**Practical value:** budget envelopes make spending limits easier to monitor by category.

### 3. Financial Analytics

The reporting service produces spending summaries from transaction data. The implementation includes category breakdowns, merchant summaries, and financial summary values consumed by the dashboard and advisor features.

**Practical value:** users can move from a list of transactions to a clearer view of spending behaviour.

### 4. AI and Intelligent Insights

The `AiAdvisorService` builds observations and recommended actions using recent spending summaries, budget status, and available financial-profile information. Its deterministic analysis can identify situations such as:

- No transactions recorded during the analysed period.
- Savings-rate patterns.
- The largest spending category.
- Merchant spending concentration.
- Budgets that are over their configured limits.
- Emergency savings runway relative to essential monthly expenses.
- Existing debt totals supplied in the financial profile.

The service defaults to deterministic analysis. When a non-fallback provider and API key are configured, it attempts the configured external AI completion endpoint and falls back to deterministic results if the live provider cannot be used.

**Important:** the repository does not contain a separately trained machine-learning model for financial predictions. The implemented baseline is rule-based/deterministic analysis with an optional external AI-provider integration path.

### 5. Goal, Career, and Wealth Planning — PEACE

**PEACE means Personal Economic Advancement & Career Engine.** It is a module inside Budget Buddy, not the name of the overall product.

The PEACE source code is organised around several capabilities:

| Capability | Implementation area | Purpose |
|---|---|---|
| Career roadmap | `peace/roadmap` | Select an opportunity and manage a career roadmap |
| Milestones | `RoadmapMilestone` | Track progress through roadmap milestones |
| Daily planning | `peace/planner` | Retrieve daily plans and create or complete tasks |
| Calendar | Planner calendar endpoint | View tasks across a date range |
| Missed-day handling | `peace/planner` | Process missed days and reschedule work |
| Pending tasks | `peace/pending-tasks` | Review, resolve, or carry forward unfinished tasks |
| Opportunity discovery | `peace/opportunities` | Browse opportunities using supported filters |
| Progress analytics | `peace/analytics` | Review progress information |
| Wealth simulation | `WealthSimulationEngine` | Calculate scenario-based wealth projections |
| Location intelligence | `LocationIntelligenceEngine` | Compare location-related financial considerations |

The PEACE module combines longer-term direction with smaller daily actions so that users can organise and monitor their development.

### 6. Receipt Management and OCR

Receipt processing is implemented in the backend using `TesseractOcrService` and `ReceiptExtractionEngine`, with Tess4J declared in Maven dependencies.

The general flow is:

1. The user uploads a receipt image.
2. The backend validates and stores the upload.
3. The OCR service attempts to recognise text.
4. The extraction engine parses recognised text into structured receipt fields.
5. The parsed result is returned for review and can be associated with transaction records through the receipt workflow.

OCR results depend on image quality, text clarity, layout, and the recognition engine. Extracted values should be reviewed before being treated as accurate financial records.

### 7. Authentication, Profiles, and Notifications

The user module provides registration, login, refresh-token, and logout operations. User and financial profile endpoints support profile information and preferences. Notifications can be retrieved and marked as read individually or in bulk.

---

## 🛠 Technology Stack

Versions below are taken from the supplied `frontend/package.json`, `frontend/package-lock.json`, and `backend/pom.xml`. For frontend dependencies, `package.json` declares semver ranges; the lockfile records the resolved dependency versions.

### Frontend

[![React](https://img.shields.io/badge/React-18.3.1-61DAFB?style=for-the-badge&logo=react&logoColor=black)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-%5E5.7.2-3178C6?style=for-the-badge&logo=typescript&logoColor=white)](https://www.typescriptlang.org/)
[![Vite](https://img.shields.io/badge/Vite-%5E6.0.3-646CFF?style=for-the-badge&logo=vite&logoColor=white)](https://vite.dev/)
[![Tailwind CSS](https://img.shields.io/badge/Tailwind%20CSS-%5E3.4.16-06B6D4?style=for-the-badge&logo=tailwindcss&logoColor=white)](https://tailwindcss.com/)

### Backend and Database Libraries

[![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.java.com/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.4-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Maven](https://img.shields.io/badge/Maven-Project-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![MySQL Connector](https://img.shields.io/badge/MySQL%20Connector-JDBC-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://dev.mysql.com/doc/connector-j/en/)
[![Flyway](https://img.shields.io/badge/Flyway-Database%20Migrations-CC0200?style=for-the-badge&logo=flyway&logoColor=white)](https://flywaydb.org/)

### Security, OCR, and API Documentation

[![Spring Security](https://img.shields.io/badge/Spring%20Security-Enabled-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)](https://spring.io/projects/spring-security)
[![JWT](https://img.shields.io/badge/JWT-0.12.6-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white)](https://github.com/jwtk/jjwt)
[![Tess4J](https://img.shields.io/badge/Tess4J-5.12.0-4B8BBE?style=for-the-badge)](https://github.com/nguyenq/tess4j)
[![OpenAPI](https://img.shields.io/badge/OpenAPI%20UI-2.6.0-6BA539?style=for-the-badge&logo=swagger&logoColor=white)](https://springdoc.org/)

### DevOps and Hosting

[![Docker](https://img.shields.io/badge/Docker-Containerized-2496ED?style=for-the-badge&logo=docker&logoColor=white)](https://www.docker.com/)
[![Netlify](https://img.shields.io/badge/Frontend-Netlify-00C7B7?style=for-the-badge&logo=netlify&logoColor=white)](https://www.netlify.com/)
[![Render](https://img.shields.io/badge/Backend-Render-46E3B7?style=for-the-badge&logo=render&logoColor=black)](https://render.com/)
[![GitHub](https://img.shields.io/badge/Source-GitHub-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/SatishReddy2804/Budget-Buddy)

### Technology Reference

| Category | Technology | Version declared in supplied source | Purpose |
|---|---|---:|---|
| Frontend | React | `^18.3.1` | Component-based user interface |
| Frontend | React DOM | `^18.3.1` | Browser rendering |
| Language | TypeScript | `^5.7.2` | Typed frontend development |
| Build tool | Vite | `^6.0.3` | Frontend development and production build |
| Routing | React Router DOM | `^6.28.0` | Client-side routing |
| Styling | Tailwind CSS | `^3.4.16` | Utility-first styling |
| Data fetching | TanStack Query | `^5.62.0` | Server-state and query management |
| HTTP client | Axios | `^1.7.9` | REST API communication |
| State management | Zustand | `^5.0.2` | Client-side state |
| Charts | Recharts | `^2.15.0` | Data visualisation |
| Forms | React Hook Form | `^7.54.0` | Form state and handling |
| Validation | Zod | `^3.24.1` | Schema validation |
| Internationalisation | i18next | `^24.2.0` | Language support |
| Backend language | Java | `17` | Backend runtime and language level |
| Backend framework | Spring Boot | `3.3.4` | REST API and application framework |
| Build tool | Maven | Configured in `pom.xml` | Backend dependency and build management |
| Persistence | Spring Data JPA | Managed by Spring Boot | ORM and repository layer |
| Security | Spring Security | Managed by Spring Boot | API security and authentication |
| JWT | JJWT | `0.12.6` | JWT token handling |
| Database driver | MySQL Connector/J | Managed by Spring Boot parent | MySQL JDBC connectivity in this repository snapshot |
| Local database | H2 | Runtime dependency | In-memory development/test database |
| Database migrations | Flyway Core / Flyway MySQL | Managed by Spring Boot parent | Versioned schema migrations |
| OCR | Tess4J | `5.12.0` | Java integration for Tesseract OCR |
| API documentation | Springdoc OpenAPI | `2.6.0` | OpenAPI and Swagger UI |
| Containerisation | Docker | Dockerfile present | Containerised backend deployment |
| Frontend hosting | Netlify | Platform-managed | Static frontend hosting |
| Backend hosting | Render | Platform-managed | Backend hosting |

> **Database configuration note — read before deploying:** The supplied ZIP's production configuration (`application-prod.yml`), Maven dependencies, and Flyway module configure **MySQL**, not PostgreSQL. The maintainer-provided live deployment details identify Supabase PostgreSQL, but that live database setup is not represented by this ZIP snapshot. Therefore, this README does not claim that this exact repository snapshot is configured to connect to Supabase PostgreSQL. Align the checked-in JDBC driver, Hibernate dialect, Flyway database module, and migration compatibility with the intended production database before using this ZIP as the reproducible deployment source.

---

## 🏗 System Architecture

Budget Buddy uses a modular monolith backend: the application is organised into domain modules within one Spring Boot application rather than independently deployed microservices.

```mermaid
flowchart TD
    USER[User / Browser]

    subgraph FRONTEND["Frontend Application"]
        UI[React + TypeScript UI]
        ROUTES[React Router and Protected Routes]
        API_CLIENT[Axios API Client]
        UI --> ROUTES
        ROUTES --> API_CLIENT
    end

    subgraph BACKEND["Spring Boot Modular Monolith"]
        SECURITY[Spring Security + JWT Filter]
        AUTH[Authentication and User Module]
        EXPENSE[Expense, Budget and Receipt Modules]
        REPORTS[Reporting and Analytics]
        AI[AI Advisor Service]
        PEACE[PEACE Planning and Wealth Engines]
        NOTIFY[Notification Module]

        SECURITY --> AUTH
        SECURITY --> EXPENSE
        SECURITY --> REPORTS
        SECURITY --> AI
        SECURITY --> PEACE
        SECURITY --> NOTIFY
        EXPENSE --> REPORTS
        REPORTS --> AI
    end

    subgraph DATA["Relational Persistence"]
        DB[(Configured Relational Database)]
        FILES[(Receipt Upload Storage)]
    end

    USER --> UI
    API_CLIENT -->|HTTPS REST /api/v1| SECURITY
    AUTH --> DB
    EXPENSE --> DB
    REPORTS --> DB
    PEACE --> DB
    NOTIFY --> DB
    EXPENSE --> FILES
```

The repository snapshot configures H2 for local development and MySQL for its production profile. The live deployment's reported Supabase PostgreSQL setup is not reflected in the supplied production configuration; see the database configuration note above.

## 🔄 Application Workflow

```mermaid
flowchart TD
    A[Open Budget Buddy] --> B{Existing account?}
    B -->|No| C[Register]
    B -->|Yes| D[Login]
    C --> E[Authenticated application]
    D --> E
    E --> F[Dashboard]
    F --> G[Record income or expense]
    F --> H[Create or review budgets]
    F --> I[Review financial summaries]
    F --> J[Upload and review receipt]
    F --> K[Open PEACE]

    G --> I
    H --> I
    J --> G
    I --> L[Financial observations and actions]

    K --> M[Explore opportunities]
    K --> N[Manage career roadmap]
    K --> O[Plan daily tasks]
    K --> P[Review progress]
    K --> Q[Run wealth simulation]
```

## 🗄 Database Architecture

### Database overview

The repository contains three Flyway migration scripts:

- `V1__init_schema.sql` — initial relational schema.
- `V2__seed_data.sql` — seed data.
- `V3__audit_enhancements.sql` — additional schema/index enhancement.

The initial schema defines the following principal tables:

| Table | Purpose |
|---|---|
| `users` | User account records |
| `refresh_tokens` | Refresh-token records associated with users |
| `user_profiles` | Personal profile details |
| `financial_profiles` | Financial profile information |
| `opportunities` | PEACE opportunity catalogue |
| `career_roadmaps` | User career roadmaps |
| `roadmap_milestones` | Milestones belonging to roadmaps |
| `daily_plans` | User daily plans |
| `tasks` | Tasks associated with plans and users |
| `pending_tasks` | Tasks requiring follow-up |
| `rescheduling_history` | History of task rescheduling |
| `expense_categories` | Expense categories |
| `receipts` | Uploaded receipt metadata and processing status |
| `receipt_line_items` | Extracted line items associated with receipts |
| `transactions` | Income and expense transaction records |
| `budgets` | User budget records |
| `notifications` | User notification records |

### Entity relationship diagram

The following diagram focuses on the explicit foreign-key relationships defined in `V1__init_schema.sql`.

```mermaid
erDiagram
    USERS ||--o{ REFRESH_TOKENS : has
    USERS ||--o{ USER_PROFILES : has
    USERS ||--o{ FINANCIAL_PROFILES : has
    USERS ||--o{ CAREER_ROADMAPS : owns
    USERS ||--o{ DAILY_PLANS : owns
    USERS ||--o{ TASKS : owns
    USERS ||--o{ PENDING_TASKS : owns
    USERS ||--o{ RESCHEDULING_HISTORY : records
    USERS ||--o{ RECEIPTS : uploads
    USERS ||--o{ TRANSACTIONS : records
    USERS ||--o{ BUDGETS : creates
    USERS ||--o{ NOTIFICATIONS : receives

    CAREER_ROADMAPS ||--o{ ROADMAP_MILESTONES : contains
    DAILY_PLANS ||--o{ TASKS : contains
    TASKS ||--o{ PENDING_TASKS : may_generate
    RECEIPTS ||--o{ RECEIPT_LINE_ITEMS : contains
    RECEIPTS o|--o{ TRANSACTIONS : linked_to
    EXPENSE_CATEGORIES o|--o{ TRANSACTIONS : categorises
    EXPENSE_CATEGORIES ||--o{ BUDGETS : groups

    USERS {
        bigint id PK
    }
    REFRESH_TOKENS {
        bigint id PK
        bigint user_id FK
    }
    USER_PROFILES {
        bigint id PK
        bigint user_id FK
    }
    FINANCIAL_PROFILES {
        bigint id PK
        bigint user_id FK
    }
    OPPORTUNITIES {
        bigint id PK
    }
    CAREER_ROADMAPS {
        bigint id PK
        bigint user_id FK
    }
    ROADMAP_MILESTONES {
        bigint id PK
        bigint roadmap_id FK
    }
    DAILY_PLANS {
        bigint id PK
        bigint user_id FK
    }
    TASKS {
        bigint id PK
        bigint daily_plan_id FK
        bigint user_id FK
    }
    PENDING_TASKS {
        bigint id PK
        bigint user_id FK
        bigint original_task_id FK
    }
    RESCHEDULING_HISTORY {
        bigint id PK
        bigint user_id FK
    }
    EXPENSE_CATEGORIES {
        bigint id PK
    }
    RECEIPTS {
        bigint id PK
        bigint user_id FK
    }
    RECEIPT_LINE_ITEMS {
        bigint id PK
        bigint receipt_id FK
    }
    TRANSACTIONS {
        bigint id PK
        bigint user_id FK
        bigint receipt_id FK
        bigint category_id FK
    }
    BUDGETS {
        bigint id PK
        bigint user_id FK
        bigint category_id FK
    }
    NOTIFICATIONS {
        bigint id PK
        bigint user_id FK
    }
```

The diagram represents the foreign-key relationships explicitly declared in the initial migration. `OPPORTUNITIES` is shown as a standalone catalogue table because the migration does not declare a direct foreign key from it in the schema shown.

---

## 🔌 API Reference

The backend exposes versioned REST endpoints under `/api/v1`. The table below is derived from controller request mappings in the supplied source tree. It is a route overview, not a complete OpenAPI contract.

### Authentication and users

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/v1/auth/register` | Register an account |
| `POST` | `/api/v1/auth/login` | Authenticate a user |
| `POST` | `/api/v1/auth/refresh-token` | Refresh access credentials |
| `POST` | `/api/v1/auth/logout` | Log out / process token revocation |
| `GET` | `/api/v1/users/me` | Retrieve current user information |
| `GET` | `/api/v1/users/profile` | Retrieve profile |
| `POST` | `/api/v1/users/profile` | Create or update profile |
| `GET` | `/api/v1/users/financial-profile` | Retrieve financial profile |
| `POST` | `/api/v1/users/financial-profile` | Create or update financial profile |
| `PUT` | `/api/v1/users/change-password` | Change account password |
| `PUT` | `/api/v1/users/preferences` | Update user preferences |
| `GET` | `/api/v1/users/export` | Export user data |
| `DELETE` | `/api/v1/users/account` | Delete user account |

### Expenses, budgets, receipts, and reports

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/v1/categories` | List expense categories |
| `POST` | `/api/v1/categories` | Create a category |
| `GET` | `/api/v1/transactions` | List transactions |
| `POST` | `/api/v1/transactions` | Create a transaction |
| `PUT` | `/api/v1/transactions/{id}` | Update a transaction |
| `DELETE` | `/api/v1/transactions/{id}` | Delete a transaction |
| `GET` | `/api/v1/transactions/export/csv` | Export transactions as CSV |
| `GET` | `/api/v1/budgets` | List budgets |
| `POST` | `/api/v1/budgets` | Create a budget |
| `DELETE` | `/api/v1/budgets/{id}` | Delete a budget |
| `POST` | `/api/v1/receipts/upload` | Upload and process a receipt image |
| `GET` | `/api/v1/receipts/{id}` | Retrieve receipt details |
| `GET` | `/api/v1/receipts/{id}/file` | Retrieve receipt file |
| `DELETE` | `/api/v1/receipts/{id}` | Delete a receipt |
| `GET` | `/api/v1/reports/summary` | Retrieve spending summary |

### AI and notifications

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/v1/ai/financial-insights` | Retrieve financial observations and suggested actions |
| `GET` | `/api/v1/ai/task-advice` | Retrieve task-related advice |
| `GET` | `/api/v1/notifications` | List notifications |
| `PUT` | `/api/v1/notifications/{id}/read` | Mark a notification as read |
| `PUT` | `/api/v1/notifications/read-all` | Mark all notifications as read |

### PEACE

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/v1/peace/overview` | Retrieve PEACE overview |
| `POST` | `/api/v1/peace/simulate` | Run wealth simulation |
| `GET` | `/api/v1/peace/locations` | Compare location-related financial information |
| `GET` | `/api/v1/opportunities` | List/filter opportunities |
| `GET` | `/api/v1/opportunities/{id}` | Retrieve an opportunity |
| `GET` | `/api/v1/roadmaps/active` | Retrieve active roadmap |
| `POST` | `/api/v1/roadmaps/select-opportunity/{opportunityId}` | Create/select roadmap from opportunity |
| `POST` | `/api/v1/roadmaps/milestones/{milestoneId}/toggle` | Toggle milestone completion |
| `PATCH` | `/api/v1/roadmaps/{roadmapId}/status` | Update roadmap status |
| `GET` | `/api/v1/plans/daily` | Retrieve daily plan |
| `POST` | `/api/v1/plans/tasks` | Create a task |
| `POST` | `/api/v1/plans/tasks/{taskId}/toggle` | Update task completion |
| `POST` | `/api/v1/plans/missed-day` | Handle a missed planning day |
| `GET` | `/api/v1/plans/calendar` | Retrieve tasks for a calendar range |
| `GET` | `/api/v1/pending-tasks` | List pending tasks |
| `POST` | `/api/v1/pending-tasks/{id}/resolve` | Resolve a pending task |
| `POST` | `/api/v1/pending-tasks/{id}/carry-forward` | Carry a pending task forward |
| `GET` | `/api/v1/analytics/progress` | Retrieve PEACE progress analytics |

### API documentation

Springdoc OpenAPI is configured in the backend. When enabled in the running environment, the source configuration sets the API docs path to `/api-docs` and Swagger UI path to `/swagger-ui.html`.

---

## 📁 Project Structure

The following is a compact view of the important folders and files in the supplied repository archive.

```text
Budget-Buddy/
├── .github/
│   └── workflows/
│       └── ci.yml
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/budgetbuddy/platform/
│   │   │   │   ├── ai/
│   │   │   │   ├── common/
│   │   │   │   ├── expense/
│   │   │   │   ├── notification/
│   │   │   │   ├── peace/
│   │   │   │   ├── security/
│   │   │   │   └── user/
│   │   │   └── resources/
│   │   │       ├── db/migration/
│   │   │       ├── application.yml
│   │   │       └── application-prod.yml
│   │   └── test/java/com/budgetbuddy/platform/
│   ├── Dockerfile
│   └── pom.xml
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── api/
│   │   ├── components/
│   │   ├── features/
│   │   │   ├── auth/
│   │   │   ├── dashboard/
│   │   │   ├── expenses/
│   │   │   ├── onboarding/
│   │   │   ├── peace/
│   │   │   └── settings/
│   │   ├── i18n/
│   │   ├── store/
│   │   └── types/
│   ├── .env.example
│   ├── netlify.toml
│   └── package.json
├── BUDGET_BUDDY_COMPLETION_AUDIT.md
├── docker-compose.yml
├── netlify.toml
├── render.yaml
└── README.md
```

## 💻 Local Installation and Setup

### Prerequisites

Install the following tools before starting:

- Git
- Node.js and npm (use a Node.js release supported by the installed Vite version)
- Java Development Kit (JDK) 17
- Maven (or use the Maven wrapper if one is added to the repository)
- A database compatible with the active Spring profile
- Tesseract OCR runtime if you intend to use local receipt OCR

### 1. Clone the repository

```bash
git clone https://github.com/SatishReddy2804/Budget-Buddy.git
cd Budget-Buddy
```

### 2. Configure and run the frontend

```bash
cd frontend
npm install
```

Create a local `.env` file in the `frontend` directory. The frontend API client supports both `VITE_API_URL` and `VITE_API_BASE_URL`.

```env
VITE_API_URL=http://localhost:8080/api/v1
```

Start the Vite development server:

```bash
npm run dev
```

Create a production build:

```bash
npm run build
```

Run frontend tests:

```bash
npm test
```

### 3. Configure and run the backend

Open a second terminal:

```bash
cd backend
```

The default `application.yml` profile uses an in-memory H2 database and configures the local server to use port `8080`. For a local default run:

```bash
mvn spring-boot:run
```

Build the backend:

```bash
mvn clean package
```

Run backend tests:

```bash
mvn test
```

### 4. Database configuration

The supplied repository currently has these database settings:

- Default/local profile: H2 in-memory database.
- Production profile: MySQL JDBC driver, MySQL Hibernate dialect, and Flyway MySQL module.

The production profile reads its connection values from environment variables. Do not assume that the Supabase PostgreSQL deployment can be reproduced from this ZIP without first reconciling the repository's MySQL configuration with the deployed database.

### 5. Docker

A backend Dockerfile and a root `docker-compose.yml` are present. The Render Blueprint uses the backend Dockerfile. Review the Docker and Compose configuration before running a local container so that the correct database and required environment variables are supplied.

```bash
docker compose config
docker compose up --build
```

Stop the services with:

```bash
docker compose down
```

---

## ☁️ Production Deployment

### Public application endpoints

| Component | Platform | URL |
|---|---|---|
| Frontend | Netlify | [budgetbuddy6.netlify.app](https://budgetbuddy6.netlify.app) |
| Backend API | Render | [budget-buddy-a391.onrender.com](https://budget-buddy-a391.onrender.com) |
| Source code | GitHub | [SatishReddy2804/Budget-Buddy](https://github.com/SatishReddy2804/Budget-Buddy) |
| Database | Maintainer-reported deployment | Supabase PostgreSQL |

### Deployment architecture

```mermaid
flowchart TD
    DEV[Developer] -->|Push source changes| GH[GitHub Repository]
    GH -->|Frontend build source| NETLIFY[Netlify]
    GH -->|Backend Docker source| RENDER[Render]
    USER[End User] -->|HTTPS| NETLIFY
    NETLIFY -->|REST requests /api/v1| RENDER
    RENDER -->|Database connection| DB[(Production Database)]
    RENDER -->|Receipt files| DISK[Render Persistent Disk]
```

The supplied Render Blueprint specifies a Docker-based backend service, a health-check path of `/actuator/health`, and a persistent disk mounted at `/var/data/uploads` for uploads. The Netlify configuration builds the frontend from the `frontend` directory using `npm run build` and publishes `dist`.

**Production database caveat:** the deployment details supplied by the project maintainer identify Supabase PostgreSQL. However, the uploaded repository snapshot's production configuration currently selects MySQL. The deployment diagram therefore labels the database generically. Confirm that the source branch used for the live Render service has PostgreSQL-compatible dependencies and configuration before treating this ZIP as the exact deployed backend source.

### Frontend deployment (Netlify)

The root `netlify.toml` configures:

- Base directory: `frontend`
- Build command: `npm run build`
- Publish directory: `dist`
- SPA fallback to `index.html`
- Security-related response headers

The frontend API client reads `VITE_API_URL` first, then `VITE_API_BASE_URL`. Set the selected variable to the backend base URL, including `/api/v1`, or to the backend origin (the client appends `/api/v1` when missing).

### Backend deployment (Render)

The supplied `render.yaml` configures:

- Docker runtime.
- Dockerfile: `./backend/Dockerfile`.
- Docker context: `./backend`.
- Oregon region.
- Health check: `/actuator/health`.
- Persistent upload disk mounted at `/var/data/uploads`.
- Production Spring profile.
- Database, JWT, CORS, and AI provider environment variables.

Store all private values in Render's environment-variable settings. Do not put secrets in frontend variables or commit them to Git.

---

## 🔐 Environment Variables

Variable names below are taken from the frontend API client, application configuration, and Render Blueprint. Only configure the variables required by the profile and features you are using.

### Frontend

| Variable | Purpose | Sensitive? |
|---|---|---|
| `VITE_API_URL` | Preferred API base URL; frontend client appends `/api/v1` if it is missing | No |
| `VITE_API_BASE_URL` | Alternative API base URL used when `VITE_API_URL` is not set | No |

Example local configuration:

```env
VITE_API_URL=http://localhost:8080/api/v1
```

Vite exposes `VITE_` variables to browser code. Never store passwords, private API keys, database credentials, or JWT signing secrets in frontend environment variables.

### Backend

| Variable | Purpose | Sensitive? |
|---|---|---|
| `PORT` | HTTP port used by the server/container | No |
| `SPRING_PROFILES_ACTIVE` | Selects the Spring profile, such as `prod` | No |
| `SPRING_DATASOURCE_URL` | JDBC URL override for the default datasource configuration | Yes — may contain credentials |
| `SPRING_DATASOURCE_USERNAME` | Datasource username override | Yes |
| `SPRING_DATASOURCE_PASSWORD` | Datasource password override | Yes |
| `SPRING_DATASOURCE_DRIVER` | Optional datasource driver override in the default configuration | No |
| `DATABASE_URL` | Production JDBC URL fallback used by `application-prod.yml` | Yes — may contain credentials |
| `DB_USERNAME` | Production database username fallback | Yes |
| `DB_PASSWORD` | Production database password fallback | Yes |
| `JWT_SECRET` | Secret used to sign/verify JWTs in production | Yes |
| `CORS_ALLOWED_ORIGINS` | Comma-separated allowed frontend origins | No |
| `UPLOAD_DIR` | Filesystem directory used for uploaded receipt files | No |
| `AI_PROVIDER` | Selects the configured AI provider or `fallback` mode | No |
| `AI_API_KEY` | API credential for the optional external AI provider | Yes |
| `AI_MODEL` | Model identifier passed to the configured AI provider | No |
| `AI_BASE_URL` | Base URL for the optional AI completion endpoint | No |
| `SERVER_ADDRESS` | Server bind address in the default profile | No |

Example placeholders only — replace them locally or in your hosting dashboard. Do not commit actual values:

```env
SPRING_PROFILES_ACTIVE=prod
PORT=10000
DATABASE_URL=YOUR_JDBC_CONNECTION_URL
DB_USERNAME=YOUR_DATABASE_USERNAME
DB_PASSWORD=YOUR_DATABASE_PASSWORD
JWT_SECRET=YOUR_LONG_RANDOM_SECRET
CORS_ALLOWED_ORIGINS=https://your-frontend-domain.example
UPLOAD_DIR=/var/data/uploads
AI_PROVIDER=fallback
AI_API_KEY=
AI_MODEL=YOUR_CONFIGURED_MODEL
```

> The production datasource in the supplied `application-prod.yml` explicitly uses the MySQL driver and MySQL dialect. A PostgreSQL JDBC URL alone is not sufficient to switch this source snapshot to PostgreSQL; the driver, dialect, Flyway module, and SQL migration compatibility must also be aligned.

---

## 🧪 Testing and Quality Assurance

### Test tooling found in the repository

| Area | Framework / tool | Tests found |
|---|---|---|
| Backend | Spring Boot Test / JUnit 5 | Integration, receipt extraction, PEACE engines, security/authentication |
| Backend security | Spring Security Test | Security-related test dependency |
| Frontend | Vitest | Authentication store test |
| Frontend | Testing Library / jest-dom | UI test utilities are declared |

### Backend test classes

- `BudgetBuddyIntegrationTest`
- `ReceiptExtractionEngineTest`
- `AdaptiveSchedulingEngineTest`
- `WealthSimulationEngineTest`
- `SecurityAndAuthTest`

The integration test source includes checks for user data isolation, refresh-token rotation/reuse rejection, and receipt upload validation behaviour.

### Frontend test

- `frontend/src/store/useAuthStore.test.ts`

### Run the checks

```bash
# Frontend
cd frontend
npm test
npm run build

# Backend
cd ../backend
mvn test
mvn clean package
```

**Execution status:** the test files and test scripts are present in the supplied archive. This README generation did not execute the test suites, so no passing test count, coverage percentage, or successful CI result is claimed.

The repository also includes `.github/workflows/ci.yml`; inspect the workflow file in GitHub to review the configured automated checks.

---

## 📚 Project Documentation

The supplied ZIP contains the following Markdown documentation file:

| Document | Description |
|---|---|
| [Budget Buddy Completion Audit](BUDGET_BUDDY_COMPLETION_AUDIT.md) | Codebase audit, feature-to-code review, and gap analysis |

The other requested reports — final completion report, final deployment audit, production deployment report, environment-variable guides, Netlify deployment guide, Render deployment guide, and Supabase setup guide — were **not present in the supplied ZIP**, so they are not linked here.

## 🧾 Engineering References

The following commit URLs were supplied with the README requirements. The ZIP itself does not contain the `.git` directory, so commit metadata could not be independently inspected from the archive.

- [Bug fixes](https://github.com/SatishReddy2804/Budget-Buddy/commit/a95561535316b5abcda31b68d5d94e8c857bae03)
- [Codebase audit and security/OCR/PEACE/AI fixes](https://github.com/SatishReddy2804/Budget-Buddy/commit/295234346411e0f1d8fb95c3afe2b978b727299a)
- [Production database and deployment configuration](https://github.com/SatishReddy2804/Budget-Buddy/commit/a2858e92f5f737d305296d01a319ec79915ad05)
- [PostgreSQL migration and production deployment configuration](https://github.com/SatishReddy2804/Budget-Buddy/commit/cde36d15e934573623266bc1080bfc0502fbbd5)

---

## 🔒 Security Considerations

Security-related implementation found in the supplied source includes:

- Spring Security filter-chain configuration.
- Stateless API session configuration.
- JWT authentication filter and token provider.
- BCrypt password encoder configuration.
- Protected API routes requiring authentication, with selected authentication and documentation routes permitted.
- CORS origin configuration through an environment variable.
- Request validation dependency and shared exception handling.
- Refresh-token storage and rotation workflow.
- User-scoped service/repository operations; the integration test source includes a cross-user isolation check.
- Production error responses configured not to expose exception messages, binding details, or stack traces.

These implementation details do not constitute a guarantee that the application is free of security vulnerabilities. Review the deployment configuration and run security testing before handling real financial information.

### Credential safety

**Never commit `.env` files, database passwords, JWT secrets, private API keys, or other credentials to version control.**

- Keep backend secrets in the hosting provider's secret/environment settings.
- Use a strong, randomly generated production JWT secret.
- Restrict CORS to trusted frontend origins.
- Do not put private credentials in `VITE_` variables.
- Rotate any credential that has been exposed.

---

## 🛣 Future Enhancements

The following are potential directions for future development, not claims about current functionality:

- Reconcile and standardise the checked-in production database configuration with the live database platform.
- Add broader automated frontend component and end-to-end tests.
- Publish measured test coverage and build/deployment status.
- Expand financial trend visualisations and configurable reporting periods.
- Add richer user-controlled financial goals and progress tracking.
- Improve receipt extraction accuracy and support for additional receipt layouts.
- Add further observability, audit events, and operational monitoring.

---

## 🤝 Contributing

Contributions, bug reports, and improvement suggestions are welcome.

1. Fork the repository.
2. Create a focused feature branch.
3. Make your changes with clear commit messages.
4. Run the relevant frontend and backend tests.
5. Update documentation when behaviour or configuration changes.
6. Submit a pull request describing the change and its validation.

Please avoid including credentials, personal financial information, or other sensitive data in issues, test fixtures, screenshots, or pull requests.

## 📄 License

No `LICENSE` file was present in the supplied repository archive. The project therefore does not declare an open-source license in this snapshot. Contact the repository owner before redistributing or reusing the code beyond permissions provided by applicable law.

---

<div align="center">

## Budget Buddy

### Your Money. Your Goals. Your Future.

Manage today with clarity. Plan tomorrow with purpose.

[**Launch the Live Application**](https://budgetbuddy6.netlify.app) · [**Explore the GitHub Repository**](https://github.com/SatishReddy2804/Budget-Buddy)

Thank you for taking the time to explore Budget Buddy.

</div>
