# Render Environment Variables — Budget Buddy Backend

Configure these environment variables on the **`budget-buddy-backend`** Docker Web Service in Render (or via `render.yaml` Blueprint). **Never commit real secrets or database passwords to Git.**

| Variable | Required | Example / Blueprint Source | Purpose |
| :--- | :---: | :--- | :--- |
| `SPRING_PROFILES_ACTIVE` | Yes | `prod` | Activates `application-prod.yml` (PostgreSQL, Flyway, `ddl-auto: validate`, strict JWT check) |
| `PORT` | Yes | `10000` | Port bound by Spring Boot (`server.port=${PORT:10000}`) |
| `DB_HOST` | Yes* | `fromDatabase: budget-buddy-db -> host` | Render PostgreSQL internal hostname |
| `DB_PORT` | Yes* | `fromDatabase: budget-buddy-db -> port` (`5432`) | PostgreSQL port |
| `DB_NAME` | Yes* | `fromDatabase: budget-buddy-db -> database` (`budgetbuddy`) | PostgreSQL database name |
| `DB_USER` | Yes* | `fromDatabase: budget-buddy-db -> user` | PostgreSQL application username |
| `DB_PASSWORD` | Yes* | `fromDatabase: budget-buddy-db -> password` | PostgreSQL application password |
| `DB_SSL_MODE` | No | `require` | SSL mode for PostgreSQL JDBC URL (`require` on Render, `disable` in local Docker) |
| `SPRING_DATASOURCE_URL` | Optional | `jdbc:postgresql://HOST:5432/budgetbuddy?sslmode=require` | Overrides constructed `DB_HOST`/`DB_PORT`/`DB_NAME` JDBC URL if provided directly (must start with `jdbc:postgresql://`, never `postgresql://`) |
| `SPRING_DATASOURCE_USERNAME` | Optional | `<postgres-user>` | Overrides `DB_USER` if provided directly |
| `SPRING_DATASOURCE_PASSWORD` | Optional | `<postgres-password>` | Overrides `DB_PASSWORD` if provided directly |
| `JWT_SECRET` | Yes | `generateValue: true` (32+ bytes) | Cryptographic HMAC signing key for JWTs; application fails fast in `prod` if missing or weak |
| `UPLOAD_DIR` | Yes | `/var/data/uploads` | Mount path of Render Persistent Disk for uploaded receipt images |
| `CORS_ALLOWED_ORIGINS` | Yes | `https://your-site.netlify.app` | Exact Netlify production origin(s), comma-separated |
| `AI_PROVIDER` | No | `fallback` (or `openai`) | AI advisor mode (`fallback` uses deterministic backend analysis) |
| `AI_API_KEY` | No | *(dashboard secret)* | Optional OpenAI-compatible API key (server-side only) |
| `AI_MODEL` | No | `gpt-4o-mini` | Model identifier when `AI_PROVIDER=openai` |

\* Required unless `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` are explicitly supplied.
