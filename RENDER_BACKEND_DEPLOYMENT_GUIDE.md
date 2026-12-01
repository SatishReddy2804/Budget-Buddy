# Render Backend Deployment Guide — Budget Buddy

Render hosts **only** the Dockerized Java 17 / Spring Boot 3.3.4 backend (`budget-buddy-backend`). The production database is hosted on **Supabase PostgreSQL**.

---

## Step 1: Push Latest Code to GitHub
```powershell
cd "d:\Budget Buddy"
git push -u origin main
```

---

## Step 2: Deploy on Render (Blueprint or Manual Docker Web Service)

### Option A — Using `render.yaml` Blueprint (Recommended)
1. Log in to [Render Dashboard](https://dashboard.render.com/).
2. Click **New +** -> **Blueprint** and connect your `budget-buddy` GitHub repository.
3. Render reads `render.yaml` and creates `budget-buddy-backend` (Docker Web Service, `oregon`, persistent disk `/var/data/uploads`).
4. Enter the prompted `sync: false` environment variables (Supabase credentials & `CORS_ALLOWED_ORIGINS`).

### Option B — Manual Docker Web Service
1. Click **New +** -> **Web Service** -> connect your GitHub repository.
2. Configure:
   * **Name:** `budget-buddy-backend`
   * **Runtime:** `Docker`
   * **Dockerfile Path:** `./backend/Dockerfile`
   * **Docker Context:** `./backend`
   * **Region:** `Oregon` (matching your Supabase region)
   * **Health Check Path:** `/actuator/health`
3. Under **Disks**, attach a Persistent Disk:
   * **Name:** `budget-buddy-uploads`
   * **Mount Path:** `/var/data/uploads`
   * **Size:** `1 GB`
   > **Note:** Render's free Web Service tier does not support persistent disks; a paid Starter plan (or external object storage) is required for `/var/data/uploads` persistence across restarts.

---

## Step 3: Configure Environment Variables on Render
Set the following in **Render Dashboard -> budget-buddy-backend -> Environment**:

* `SPRING_PROFILES_ACTIVE` = `prod`
* `PORT` = `10000`
* `UPLOAD_DIR` = `/var/data/uploads`
* `SUPABASE_DB_HOST` = *(from Supabase Connect -> Session Pooler)*
* `SUPABASE_DB_PORT` = `5432`
* `SUPABASE_DB_NAME` = `postgres`
* `SUPABASE_DB_USER` = *(from Supabase Connect -> Session Pooler, e.g. `postgres.<ref>`)*
* `SUPABASE_DB_PASSWORD` = *(your Supabase DB password)*
* `SUPABASE_DB_SSLMODE` = `require`
* `JWT_SECRET` = *(32+ byte random cryptographic secret)*
* `CORS_ALLOWED_ORIGINS` = `https://<your-netlify-site>.netlify.app` *(update after Netlify deploy)*
* `AI_PROVIDER` = `fallback` *(or `openai` if providing `AI_API_KEY`)*

---

## Step 4: Verify Logs & Health Check
1. Open **Logs** in Render and verify:
   * Docker build passes `mvn clean package -B` (all backend tests execute).
   * `Active Spring Profile(s): prod`
   * `Database Engine: PostgreSQL ...`
   * `Flyway Migration Status: ENABLED (applied=3, pending=0)`
2. Visit `https://<your-render-service>.onrender.com/actuator/health` -> should return `{"status":"UP"}`.
