# Budget Buddy — Production Environment Variables Reference

## 1. Backend Environment Variables (Render Web Service)

| Variable | Secret? | Required | Default / Example | Purpose |
| :--- | :---: | :---: | :--- | :--- |
| `SPRING_PROFILES_ACTIVE` | No | Yes | `prod` | Activates `application-prod.yml` (PostgreSQL, Flyway, `ddl-auto: validate`, strict JWT check) |
| `PORT` | No | Yes | `10000` | Port bound by Spring Boot (`server.port=${PORT:10000}`) |
| `SUPABASE_DB_HOST` | No | Yes | `aws-0-<region>.pooler.supabase.com` | Supabase Session Pooler hostname |
| `SUPABASE_DB_PORT` | No | Yes | `5432` | Supabase Session Pooler port |
| `SUPABASE_DB_NAME` | No | Yes | `postgres` | Supabase PostgreSQL database name |
| `SUPABASE_DB_USER` | **Yes** | Yes | `postgres.<project-ref>` | Supabase Session Pooler username |
| `SUPABASE_DB_PASSWORD` | **Yes** | Yes | *(user-configured)* | Supabase PostgreSQL password |
| `SUPABASE_DB_SSLMODE` | No | Yes | `require` | SSL mode enforced on JDBC connection |
| `JWT_SECRET` | **Yes** | Yes | *(auto-generated 32+ byte secret)* | HMAC-SHA signing secret for access JWTs |
| `UPLOAD_DIR` | No | Yes | `/var/data/uploads` | Render persistent disk mount path for receipt uploads |
| `CORS_ALLOWED_ORIGINS` | No | Yes | `https://<site>.netlify.app` | Exact allowed Netlify origin(s), comma-separated |
| `AI_PROVIDER` | No | No | `fallback` | `fallback` (deterministic) or `openai` |
| `AI_API_KEY` | **Yes** | No | *(empty)* | Optional OpenAI-compatible API key (server-side only) |
| `AI_MODEL` | No | No | `gpt-4o-mini` | Model name when `AI_PROVIDER=openai` |

---

## 2. Frontend Environment Variables (Netlify)

| Variable | Secret? | Required | Example | Purpose |
| :--- | :---: | :---: | :--- | :--- |
| `VITE_API_URL` | No (Public) | Yes | `https://budget-buddy-backend.onrender.com` | Public URL of the Render Spring Boot backend (client appends `/api/v1` automatically) |

> **Never place `SUPABASE_DB_*`, `JWT_SECRET`, or `AI_API_KEY` into Netlify or any `VITE_*` variable.**
