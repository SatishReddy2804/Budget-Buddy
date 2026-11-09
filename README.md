# Budget Buddy — Plan Smarter. Earn Better. Build Wealth.

> **AI-Powered Personal Finance, Career Growth & Wealth-Building Platform**

Budget Buddy is a full-stack, production-grade application engineered to empower individuals—both employed and unemployed—to achieve economic security, career advancement, and long-term financial independence.

---

## 🌟 Core Modules

### 1. PEACE Wealth Engine
**PEACE — Personal Economic Advancement & Career Engine** is an execution and wealth-building module designed to bridge the gap between career ambitions and disciplined financial execution:

* **Opportunity Discovery**: Personalized income-generating pathways (Technology, Freelance, Local Services, Remote Consulting) matched against user skills, available capital, and learning timelines.
* **Deterministic Wealth Simulator**: 3-scenario Monte Carlo-style compound interest simulations (Conservative 5%, Moderate 8%, Ambitious 11%) calculating savings capacity, emergency runway, required capital, and shortfall analysis with complete mathematical transparency.
* **Career Roadmap & Milestones**: Structured phased milestones guiding users from foundational skill-building to first revenue generation.
* **Adaptive Daily Planner**: Generates exactly 7 high-leverage daily tasks:
  1. `MORNING_FOCUS` — Strategic priority for the day
  2. `SKILL_LEARNING` — Deliberate practice & upskilling
  3. `INCOME_TASK` — Direct revenue-generating execution
  4. `CLIENT_OUTREACH` — Applications, networking, or client proposals
  5. `SAVINGS_ACTION` — Daily expense discipline & allocation
  6. `HEALTH_ACTION` — Mental/physical stamina preservation
  7. `REVIEW_TASK` — End-of-day reflection & backlog grooming
* **Compassionate Rescheduling Engine**: Allows users facing illness or family emergencies to postpone tasks safely without streak penalties or guilt. Incomplete tasks can be carried forward intelligently.
* **GitHub-Style Progress Heatmap**: Visualizes consistency, streaks, task completions, and rescheduling patterns.
* **Location Intelligence**: Compares cost of living, median salaries, and net savings potential across major Indian economic hubs (Bengaluru, Hyderabad, Pune, Chennai, Mumbai, Delhi-NCR, Remote).

---

### 2. Smart Expense Manager & AI Advisor
A privacy-first personal finance system:

* **OCR Receipt Scanner**: Automated text extraction and parsing using Tesseract OCR with intelligent line-item, subtotal, tax, and merchant recognition. Includes native fallbacks for zero-setup execution.
* **Transaction Ledger**: Categorized income and expense logging with search, filter, pagination, and one-click CSV export.
* **Envelope Budgeting**: Real-time category budget allocation, percentage utilization metrics, and proactive overspending alerts.
* **AI Financial Advisor**: Context-aware financial observations and actionable recommendations grounded strictly on stored user records. Includes strict educational disclaimers (not regulated financial/tax/investment advice).

---

## 🇮🇳 Multilingual Support
Budget Buddy provides native localization across 8 Indian languages:
1. **English** (`en`)
2. **Telugu** (`te` — తెలుగు)
3. **Hindi** (`hi` — हिन्दी)
4. **Tamil** (`ta` — தமிழ்)
5. **Kannada** (`kn` — ಕನ್ನಡ)
6. **Malayalam** (`ml` — മലയാളം)
7. **Marathi** (`mr` — मराठी)
8. **Bengali** (`bn` — বাংলা)

---

## 🏗️ Architecture & Technology Stack

### Backend
* **Java 17 LTS / Spring Boot 3.3.4**
* **Spring Security 6** with stateless JWT authentication & refresh-token rotation
* **Spring Data JPA & Hibernate**
* **Flyway** schema versioning & seed migrations
* **Tess4J / Tesseract OCR** receipt parsing engine with regex heuristics
* **H2 Database** (in-memory mode for development) & **MySQL 8.x** (production-ready)
* **SpringDoc OpenAPI / Swagger 3** documentation
* **JUnit 5 & Mockito** testing suite

### Frontend
* **React 18 / TypeScript / Vite**
* **Tailwind CSS** with responsive layout and system-aware dark mode
* **Zustand** client state management (persistent auth, theme, notifications)
* **TanStack React Query** for cached server-state fetching
* **React Router v6** with nested protected routes and onboarding guards
* **Recharts** interactive financial visualizations
* **i18next** internationalization runtime
* **Lucide React** icon system
* **Vitest & React Testing Library** test suite

---

## 🚀 Getting Started Locally

### Prerequisites
* **Java JDK 17+**
* **Apache Maven 3.9+**
* **Node.js 18+ & npm**

### 1. Running the Backend
From the root directory:
```bash
cd backend
mvn spring-boot:run
```
* **API Base URL**: `http://localhost:8080/api/v1`
* **Swagger UI Documentation**: `http://localhost:8080/swagger-ui.html`
* **H2 Console**: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:budgetbuddy`)

To run backend tests:
```bash
mvn test
```

### 2. Running the Frontend
From the root directory:
```bash
cd frontend
npm install
npm run dev
```
* **Frontend Application**: `http://localhost:5173`

To build the frontend for production:
```bash
npm run build
```

To run frontend tests:
```bash
npm test
```

---

# Production Deployment — Netlify + Render + Docker

## 1. Production Architecture Overview

Budget Buddy follows a decoupled cloud deployment model:

```text
                           USERS
                             |
                             v
                +-------------------------+
                |  BUDGET BUDDY FRONTEND  |
                |         NETLIFY         |
                |  (React 18, Vite, SPA)  |
                +-------------------------+
                             |
                         HTTPS API
                             |
                             v
                +-------------------------+
                |  BUDGET BUDDY BACKEND   |
                |   RENDER WEB SERVICE    |
                | (Docker, Spring Boot 3) |
                +-------------------------+
                             |
              +--------------+--------------+
              |                             |
              v                             v
    +-------------------+         +--------------------+
    |  MANAGED MYSQL    |         |  PERSISTENT DISK   |
    |  DATABASE 8.x     |         |  /var/data/uploads |
    | (Flyway Migrated) |         | (Receipt Storage)  |
    +-------------------+         +--------------------+
```

---

## 2. GitHub Repository Requirements

1. Push your Budget Buddy repository to GitHub:
   ```bash
   git remote add origin https://github.com/YOUR_USERNAME/budget-buddy.git
   git branch -M main
   git push -u origin main
   ```
2. Ensure both `frontend/` and `backend/` are present in the repository root.

---

## 3. Render Backend Deployment (Docker Web Service)

### A. Create Managed MySQL Database on Render (or Aiven / PlanetScale)
1. Go to your [Render Dashboard](https://dashboard.render.com/).
2. Click **New +** -> **PostgreSQL / MySQL** (or deploy a MySQL 8 Docker image or external service like Aiven MySQL / Railway / PlanetScale).
3. Record the credentials:
   * **Host / JDBC URL**
   * **Database Name:** `budgetbuddy`
   * **Username:** e.g. `budgetbuddy`
   * **Password:** e.g. `<secure-password>`

### B. Deploy the Backend Web Service on Render
1. In Render Dashboard, click **New +** -> **Web Service**.
2. Connect your GitHub repository (`budget-buddy`).
3. Configure the following parameters:
   * **Name:** `budget-buddy-backend`
   * **Region:** Oregon (or closest to your users)
   * **Branch:** `main`
   * **Root Directory:** `backend`
   * **Runtime:** `Docker`
   * **Dockerfile Path:** `./Dockerfile`
   * **Docker Context:** `.` (relative to root directory `backend`)
   * **Health Check Path:** `/actuator/health`
   * **Plan:** Starter

4. **Attach Persistent Disk (for Receipt Persistence):**
   * In the service settings, scroll to **Disks** -> **Add Disk**.
   * **Name:** `budget-buddy-uploads`
   * **Mount Path:** `/var/data/uploads`
   * **Size:** 1 GB (or as needed)

5. **Configure Backend Environment Variables:**
   Add these environment variables under the **Environment** tab:

   | Key | Example Value | Description |
   | :--- | :--- | :--- |
   | `SPRING_PROFILES_ACTIVE` | `prod` | Activates MySQL & Flyway production profile |
   | `PORT` | `10000` | Render assigned web port |
   | `SPRING_DATASOURCE_URL` | `jdbc:mysql://<db-host>:3306/budgetbuddy?useSSL=true&serverTimezone=UTC` | Production MySQL JDBC URL |
   | `SPRING_DATASOURCE_USERNAME` | `<db-user>` | MySQL database username |
   | `SPRING_DATASOURCE_PASSWORD` | `<db-password>` | MySQL database password |
   | `JWT_SECRET` | `<64-character-hex-secret>` | Secret key for signing JWT tokens |
   | `UPLOAD_DIR` | `/var/data/uploads` | Path to persistent disk for receipt photos |
   | `CORS_ALLOWED_ORIGINS` | `https://*.netlify.app,https://your-custom-domain.com` | Allowed frontend origins |
   | `AI_PROVIDER` | `fallback` | Deterministic AI advisor engine (or `openai`) |
   | `AI_API_KEY` | *(optional)* | OpenAI key if using LLM features |

6. Click **Create Web Service**.
7. Once deployed, Render will provide your backend URL:
   `https://budget-buddy-backend.onrender.com`

---

## 4. Netlify Frontend Deployment

### A. Deploy Frontend on Netlify
1. Log in to [Netlify](https://app.netlify.com/).
2. Click **Add new site** -> **Import an existing project**.
3. Select **GitHub** and authorize access to your `budget-buddy` repository.
4. Configure the build settings:
   * **Base directory:** `frontend`
   * **Build command:** `npm run build`
   * **Publish directory:** `dist`

5. **Configure Frontend Environment Variable:**
   Under **Site configuration** -> **Environment variables**, add:

   | Key | Value | Description |
   | :--- | :--- | :--- |
   | `VITE_API_BASE_URL` | `https://budget-buddy-backend.onrender.com` | Your live Render backend URL |

6. Click **Deploy Site**.
7. Netlify will build and deploy your site, providing a live URL:
   `https://budget-buddy-YOUR-SITE.netlify.app`

### B. SPA Client-Side Routing
Budget Buddy includes `frontend/public/_redirects` (`/* /index.html 200`) and `frontend/netlify.toml`. All deep routes (e.g. `/dashboard`, `/peace/planner`, `/expenses/transactions`) automatically route to the Single Page Application without 404 errors.

---

## 5. Local Full-Stack Deployment with Docker Compose

To test the entire containerized production stack locally (MySQL 8 + Dockerized Backend + React Frontend):

```bash
# 1. Start all services
docker compose up --build -d

# 2. View running containers
docker compose ps

# 3. View live application logs
docker compose logs -f backend

# 4. Stop all services (preserves data volumes)
docker compose down
```

* **Frontend:** `http://localhost:3000`
* **Backend API:** `http://localhost:8080/api/v1`
* **Swagger Documentation:** `http://localhost:8080/swagger-ui.html`
* **MySQL:** `localhost:3306` (Database: `budgetbuddy`)

---

## 6. Continuous Deployment & GitHub Actions

The repository includes `.github/workflows/ci.yml`. On every push or pull request to `main`:
1. **Frontend CI:** Installs dependencies, runs Vitest unit tests, and builds the production bundle.
2. **Backend CI:** Runs JDK 17 Maven test suite and verifies Docker container image build.
3. **Netlify & Render:** Automatically redeploy when tests pass on `main`.

---

## 7. Production Troubleshooting & Health Checks

### Health Check Endpoint
Verify backend readiness at any time:
```bash
curl https://budget-buddy-backend.onrender.com/actuator/health
# Response: {"status":"UP"}
```

### Common Issues & Solutions:
1. **CORS Rejection (`403 Forbidden` / `blocked by CORS policy`):**
   * Verify that your Netlify URL is listed in Render's `CORS_ALLOWED_ORIGINS` environment variable (e.g. `https://*.netlify.app,https://budget-buddy-live.netlify.app`).
2. **Missing Database Tables:**
   * Flyway automatically executes migrations on boot. Check Render runtime logs for `Successfully applied 2 migrations`.
3. **Receipt Images Disappearing After Restart:**
   * Ensure the persistent disk is mounted at `/var/data/uploads` and `UPLOAD_DIR=/var/data/uploads` is set.
4. **Vite API Connection:**
   * If API calls fail with `http://localhost:8080`, ensure `VITE_API_BASE_URL` was configured in Netlify before the build ran. Trigger a **Clear cache and deploy site** in Netlify.

---

## 🔒 Security & Data Integrity

* **BCrypt Hashing:** Passwords are encrypted with strength 12.
* **Stateless JWTs:** Secure token authentication with automatic token refresh.
* **Deterministic Calculations:** All financial numbers and projections are calculated using backend mathematics rather than unbounded AI hallucinations.
* **Educational Disclaimers:** All AI-driven advice includes clear disclaimers that it is for educational purposes only.

---

## 📜 License
MIT License. Built for portfolio, educational, and personal empowerment demonstrations.
