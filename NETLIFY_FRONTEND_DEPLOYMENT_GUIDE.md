# Netlify Frontend Deployment Guide — Budget Buddy

Netlify hosts the **React 18 + TypeScript + Vite** frontend. It communicates exclusively with the Render Spring Boot backend over HTTPS.

---

## Step 1: Import Project into Netlify
1. Log in to [Netlify](https://app.netlify.com/).
2. Click **Add new site** -> **Import an existing project**.
3. Select **GitHub** and choose your `budget-buddy` repository.

---

## Step 2: Verify Build Settings
`netlify.toml` at the repository root configures these automatically, or verify them in the UI:
* **Base directory:** `frontend`
* **Build command:** `npm run build`
* **Publish directory:** `dist`

---

## Step 3: Set Frontend Environment Variable
Before deploying, go to **Site configuration -> Environment variables** and add:

* **Key:** `VITE_API_URL`
* **Value:** `https://<your-render-backend>.onrender.com` *(replace with your actual Render URL; do NOT add a trailing slash or `/api/v1`)*

> **Security:** Never add `SUPABASE_DB_*`, `JWT_SECRET`, or `AI_API_KEY` to Netlify.

---

## Step 4: Deploy & Wire CORS on Render
1. Click **Deploy site** and wait for `npm run build` to succeed.
2. Copy your assigned Netlify URL (e.g. `https://budget-buddy-xxxx.netlify.app`).
3. Go to **Render Dashboard -> budget-buddy-backend -> Environment**.
4. Set `CORS_ALLOWED_ORIGINS` to your exact Netlify URL:
   `https://budget-buddy-xxxx.netlify.app`
5. Save and trigger a **Manual Deploy / Restart** on Render.

---

## Step 5: End-to-End Verification
1. Open your Netlify URL and verify SPA routing (refresh on `/login`, `/dashboard`, `/peace/planner` — no 404s).
2. Register a test user, complete onboarding, test PEACE Opportunity Discovery, Wealth Simulator, Daily Planner, add a transaction, and upload a receipt image.
3. Log out and log back in to verify all records persist in Supabase PostgreSQL.
