# Supabase PostgreSQL Setup Guide — Budget Buddy

This guide explains how to provision your production **Supabase PostgreSQL** database and connect it to the **Budget Buddy** Spring Boot backend on Render.

---

## Step 1: Create a Supabase Account & Project
1. Go to [https://supabase.com](https://supabase.com) and sign in (or create a free account).
2. Click **New Project**.
3. Choose your Organization, then enter:
   * **Name:** `budget-buddy-prod`
   * **Database Password:** Generate a strong password (save it securely in a password manager — avoid unescaped special characters or store it safely in Render environment variables).
   * **Region:** Select the region closest to your Render backend (e.g., **US West (Oregon)** to match `region: oregon` in `render.yaml`).
4. Click **Create new project** and wait ~1–2 minutes for PostgreSQL provisioning to finish.

---

## Step 2: Retrieve Session Pooler Connection Details
> **Important:** Use **Session Pooler** (IPv4-compatible, supports Hibernate/JPA prepared statements cleanly). Do **not** use Transaction Pooler or Supabase's `https://...supabase.co` API URL as the database host.

1. In your Supabase Project Dashboard, click the **Connect** button in the top toolbar.
2. Select **Method: Session pooler** (or **ORM / JDBC** -> **Session pooler**).
3. Copy the individual connection parameters shown:
   * **Host** (`SUPABASE_DB_HOST`): e.g. `aws-0-us-west-1.pooler.supabase.com` *(use the exact host shown in your dashboard)*
   * **Port** (`SUPABASE_DB_PORT`): `5432`
   * **Database** (`SUPABASE_DB_NAME`): `postgres`
   * **User** (`SUPABASE_DB_USER`): e.g. `postgres.<your-project-ref>` *(use the exact username shown in Session Pooler!)*
   * **Password** (`SUPABASE_DB_PASSWORD`): The database password you set in Step 1.
   * **SSL Mode** (`SUPABASE_DB_SSLMODE`): `require`

---

## Step 3: How Schema Initialization Works (Flyway)
* Your new Supabase database starts completely empty.
* Do **not** manually run SQL scripts or enable Hibernate `ddl-auto: update` in production.
* When the Budget Buddy backend starts on Render with `SPRING_PROFILES_ACTIVE=prod`, **Flyway** automatically connects via JDBC:
  ```text
  jdbc:postgresql://${SUPABASE_DB_HOST}:${SUPABASE_DB_PORT}/${SUPABASE_DB_NAME}?sslmode=require
  ```
  and executes:
  1. `V1__init_schema.sql` — Creates all 17 tables, foreign keys, unique constraints, and indexes.
  2. `V2__seed_data.sql` — Seeds the 11 default expense categories and initial 8 PEACE opportunities.
  3. `V3__audit_enhancements.sql` — Adds `file_hash` / `payment_method` receipt columns and seeds the remaining 5 PEACE opportunity categories (13 total).
* Hibernate then runs `ddl-auto: validate` to verify the schema matches all JPA entities.

---

## Step 4: Verify Database Connection
After deploying the Render backend, check:
1. Render **Logs** for:
   * `Flyway Migration Status: ENABLED (applied=3, pending=0)`
   * `Budget Buddy Backend Started Successfully`
2. Open `https://<your-render-backend>.onrender.com/actuator/health` and confirm `{"status":"UP"}`.
3. In **Supabase Dashboard → Table Editor**, confirm all tables (`users`, `transactions`, `receipts`, `opportunities`, etc.) appear.
