# Resume lines for ManageX

Only claim what you can explain. Every line below is true of the code in this repo.

**Title line**
ManageX: Hackathon and Task Management Platform | Java 21, Spring Boot, Spring Security, JPA, MySQL, Thymeleaf, Docker | [live link] | [GitHub link]

**Bullets (pick 3 or 4)**
- Built a role-based platform (admin, team leader, member, judge) where teams register, manage tasks, and submit projects with live links, and judges score them on a ranked leaderboard.
- Migrated the app from Servlets/JSP/JDBC to Spring Boot with Spring Security, Spring Data JPA and Thymeleaf, keeping the existing MySQL schema and user passwords working.
- Secured the app with role-based access, CSRF protection, BCrypt password hashing, server-side ownership checks, and an email one-time-code password reset with expiry and attempt limits.
- Wrote 13 automated tests (JUnit 5, MockMvc) covering scoring and ranking, access control per role, and page rendering with real data.
- Containerised with a multi-stage Docker build (about 250 MB in a 512 MB container) and deployed free on Render with TiDB Cloud (MySQL-compatible), with a health check and a scheduled keep-warm job.

**Interview answers**
- *Why migrate?* The Servlet version hand-rolled sessions, SQL and security; Spring gives tested building blocks for each.
- *Hardest bug?* Two found only by running the real app: a lazy-loading error when saving feedback, and a failing health check caused by the mail indicator reporting DOWN with no SMTP configured.
- *How is a leaderboard fair?* One review per judge per project, ranked by the average, so more judges does not mean a higher score.
- *Honest framing:* say "designed for a hackathon like ours" unless it was actually run at an event.
