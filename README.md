# ManageX

**Live demo: https://managex-o8yt.onrender.com** &nbsp;|&nbsp; [Public leaderboard](https://managex-o8yt.onrender.com/leaderboard)

> Hosted on Render's free plan with a TiDB Cloud (MySQL-compatible) database. A keep-warm job pings it every 10 minutes, but if it has been idle the first load can take up to a minute. Create an account on the register page to try the team leader or team member view. Admin and judge accounts are created by the admin.

<p align="center">
  <img src="docs/screenshots/login.jpg" alt="ManageX login page" width="48%">
  <img src="docs/screenshots/leaderboard.jpg" alt="ManageX public hackathon leaderboard" width="48%">
</p>

A role-based task management app that doubles as a **hackathon review platform**: teams register and add members, work through tasks, submit their project with a **live link**, and judges score it on a leaderboard.

Built with **Spring Boot 4, Spring Security, Spring Data JPA, Thymeleaf and MySQL**. Migrated from a Servlet/JSP application.

## Features

| Role | What they can do |
|---|---|
| **Admin** (hackathon head) | Sees the leaderboard, creates and assigns tasks, makes users judges, can also score projects |
| **Team leader** | Creates teams, adds members, sets task priority and dates, gives feedback, submits the team's project (live link, repo, demo video), reads judge feedback |
| **Team member** | Sees assigned tasks, marks them complete, gives feedback |
| **Judge** | Opens each project's live link, scores it 1 to 10 on innovation, technical depth, design and impact (max 40), leaves feedback |

Plus a public **leaderboard**, and **forgot password** with a 6-digit code sent by email.

## Tech stack

| Layer | Technology |
|---|---|
| Framework | Spring Boot 4.2, Java 21, Maven |
| Web | Spring MVC, Thymeleaf (server-rendered, same-origin session) |
| Security | Spring Security: form login, role-based access, CSRF protection, BCrypt |
| Data | Spring Data JPA (Hibernate), HikariCP connection pool, MySQL 8 / TiDB |
| Mail | Spring Mail (SMTP) |
| Ops | Actuator health check, Docker multi-stage build, Render blueprint, GitHub Actions keep-warm |
| Tests | JUnit 5, Spring Boot Test, MockMvc, H2 |

## Architecture

```
Browser -> Spring Security filter chain (login, roles, CSRF)
        -> Controllers (Auth, Admin, Leader, Member, Judge)
        -> Services (Task, Team, Hackathon, PasswordReset, User, Mail)
        -> Spring Data repositories -> MySQL
```

## Design decisions

- **Ownership is checked on the server.** A leader can only change tasks and submit projects for their own teams, and a member can only complete tasks assigned to them.
- **One review per judge per project** (unique key). Scoring again updates the old score. The leaderboard ranks by the **average** of judges, so a project with more judges is not favoured.
- **Registration cannot create an admin or judge.** Those roles are given by an admin.
- **Project links are restricted to `http` and `https`**, and open with `noopener noreferrer`.
- **Passwords are BCrypt hashes.** Accounts created by the old version still log in, because the stored hashes use the same standard format.
- **Password reset codes** expire after 10 minutes, lock after 5 wrong tries, and the page gives the same answer for unknown emails.
- **Existing database kept as is.** Entities map to the original tables, `ddl-auto=none`, and the schema script only uses `IF NOT EXISTS`.
- **Small footprint** (about 250 MB in a 512 MB container): pool of 4 connections, 20 Tomcat threads, JVM tuned for containers.

## Run it locally

Needs Docker.

```bash
docker compose up --build
```

Open http://localhost:8095 and log in as `admin` / `localadmin1` (local test values from `docker-compose.yml`).
Forgot-password codes are printed in the app log when no SMTP server is configured.

Run the tests (no database needed, they use H2):

```bash
mvn test
```

## Configuration (environment variables)

| Variable | Purpose |
|---|---|
| `DB_URL`, `DB_USER`, `DB_PASS` | MySQL connection, for example `jdbc:mysql://host:4000/db?sslMode=VERIFY_IDENTITY` |
| `ADMIN_USER`, `ADMIN_PASSWORD` | First admin, created once when no admin exists (password 8+ characters) |
| `SMTP_HOST`, `SMTP_PORT`, `SMTP_USER`, `SMTP_PASS`, `SMTP_FROM` | Email for password reset codes (optional) |
| `PORT` | HTTP port (set by Render) |

See [DEPLOY.md](DEPLOY.md) for the free deployment on Render and TiDB Cloud, and [HACKATHON.md](HACKATHON.md) for the hackathon workflow.

## History

Started as a Servlet, JSP and JDBC project. Rewritten on Spring Boot with Spring Security, JPA and Thymeleaf, with hackathon mode, password reset by email and automated tests added. The git history keeps both versions.
