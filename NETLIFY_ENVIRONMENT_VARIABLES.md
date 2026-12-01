# Netlify Environment Variables — Budget Buddy Frontend

Configure this environment variable in **Netlify Dashboard -> Site configuration -> Environment variables** before running a production build.

| Variable | Required | Example Value | Purpose |
| :--- | :---: | :--- | :--- |
| `VITE_API_URL` | Yes | `https://budget-buddy-backend.onrender.com` | Public URL of the deployed Render Spring Boot backend (the frontend normalizes and appends `/api/v1` automatically; do not include a trailing slash or duplicate `/api/v1`). |

> **Security Notice:** All `VITE_*` variables are embedded into the public browser bundle at build time. **Never** place database credentials, `JWT_SECRET`, `AI_API_KEY`, or any private server secrets in Netlify environment variables.

### Netlify Build Settings
* **Base directory:** `frontend`
* **Build command:** `npm run build`
* **Publish directory:** `dist`
* **SPA Routing:** Handled by `frontend/public/_redirects` (`/* /index.html 200`) and `netlify.toml`.
