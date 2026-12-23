# Deploy ManageX for free (Render + TiDB Cloud)

1. **Database** — create a free TiDB Cloud Serverless cluster (MySQL-compatible, TLS required).
   Create a database `task_management_db` and copy host, port (4000), user, password.
2. **Render** — New > Blueprint > connect this repo (it reads `render.yaml`), or New > Web Service > Docker > Free plan, then set these environment variables:
   Environment variables:

   | Name | Value |
   |------|-------|
   | `DB_URL` | `jdbc:mysql://<host>:4000/task_management_db?sslMode=VERIFY_IDENTITY` |
   | `DB_USER` | your DB user |
   | `DB_PASS` | your DB password |
   | `ADMIN_USER` | e.g. `admin` |
   | `ADMIN_PASSWORD` | a new strong password (8+ chars) |

3. Deploy. Tables are created on first start and the admin is seeded from the env vars.
4. Free plan sleeps after ~15 min idle: first visit takes about a minute to wake.

Local test: `docker compose up --build` then open http://localhost:8095 (admin / localadmin1).

## Forgot-password emails (optional, free)
The reset code is sent over SMTP. Add these env vars in Render (Brevo free SMTP or a Gmail app password both work):
`SMTP_HOST`, `SMTP_PORT` (587), `SMTP_USER`, `SMTP_PASS`, `SMTP_FROM`.
Without them, codes are only printed in the server log (fine for local testing, not for friends).

## Notes for the Spring Boot version
- Health check path: `/actuator/health` (already set in `render.yaml`).
- The environment variable names did not change in the migration, so existing Render settings keep working.
- Old `.jsp` addresses (for example `/leaderboard.jsp`) redirect to the new ones.
- Tables are created with `CREATE TABLE IF NOT EXISTS` on startup; existing data is not touched.
