<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset=".github/assets/banner-dark.svg">
    <source media="(prefers-color-scheme: light)" srcset=".github/assets/banner-light.svg">
    <img src=".github/assets/banner-dark.svg" width="100%" alt="ManageX: cards for admin, team leader and team member slide in.">
  </picture>
</p>

ManageX is a task management web app with three roles. Admins manage users and tasks, team leaders build teams and assign work, and team members track and complete their tasks and leave feedback. It is built with Java Servlets, JSP, JDBC and MySQL, with no framework.

![Java](https://img.shields.io/badge/Java-22-1E1B26?logo=openjdk&logoColor=FF4DA6)
![Servlets](https://img.shields.io/badge/Servlets-Tomcat_9-1E1B26?logo=apachetomcat&logoColor=FF4DA6)
![JSP](https://img.shields.io/badge/JSP-JSTL_1.2-1E1B26?logoColor=4DD0E1)
![MySQL](https://img.shields.io/badge/MySQL-8-1E1B26?logo=mysql&logoColor=4DD0E1)
![Bootstrap](https://img.shields.io/badge/Bootstrap-5-1E1B26?logo=bootstrap&logoColor=4DD0E1)

## Roles

| Role | Page | What they can do |
|---|---|---|
| Admin | `/admin` | Manage users and roles, see system statistics, create and delete tasks |
| Team leader | `/teamleader` | Create teams, assign tasks to members, set priorities and deadlines, give feedback |
| Team member | `/teammember` | View assigned tasks, mark them complete, submit feedback |

New users sign up at `/register`. After login, the user's role is stored in the HTTP session and the matching servlet serves the dashboard.

## How it fits together

```mermaid
flowchart LR
    B["Browser"] --> J["JSP pages<br/>login · register · 3 dashboards"]
    J --> S["Servlets<br/>/login /register /admin<br/>/teamleader /teammember /logout"]
    S --> D["DAOs<br/>User · Team · Task · Feedback"]
    D -->|JDBC| M[("MySQL<br/>task_management_db")]
    S -. "session: user, role" .- J
```

## Database

Five tables: `users`, `teams`, `team_members`, `tasks` and `feedback`. The full script, including an admin seed row, is in [database/schema.sql](database/schema.sql).

```mermaid
erDiagram
    users ||--o{ team_members : joins
    teams ||--o{ team_members : has
    users ||--o{ tasks : "is assigned"
    users ||--o{ feedback : gives
    tasks ||--o{ feedback : receives
```

## Run it locally

You need JDK 22 (the Eclipse project is set to Java 22), Apache Tomcat 9 (the code uses `javax.servlet`) and MySQL 8.

1. Run `database/schema.sql` in MySQL to create `task_management_db`.
2. Open `src/main/java/daos/DatabaseConnection.java` and set your own MySQL user and password.
3. Import the folder into Eclipse as an existing project, add a Tomcat 9 server, then choose Run As, Run on Server.
4. Open `http://localhost:8080/TaskManagementSystem/`. The context path follows the project name.

`jstl-1.2.jar` and the MySQL connector 8.0.33 are already in `WEB-INF/lib`.

## Security notes

- `DatabaseConnection.java` holds the MySQL user and password as literals, and the compiled copy in `build/classes` does too. Move them to environment variables and change the password if it is in use anywhere.
- Passwords are saved in plain text. The code comments say hashing with BCrypt is planned.
- The seeded admin account in `schema.sql` has a known password. Change it before any real use.

## Project structure

```
src/main/java/
├── servlets/   Login, Register, Logout, Admin, TeamLeader, TeamMember
├── daos/       DatabaseConnection, UserDAO, TeamDAO, TaskDAO, FeedbackDAO
└── models/     User, Team, Task, Feedback
src/main/webapp/  JSP pages, style.css, WEB-INF/lib (JSTL, MySQL connector)
database/schema.sql
build/          compiled classes committed from an IDE build
```

## Author

**Shaik Nayeem Basha**, Associate Software Engineer.
[GitHub](https://github.com/Nayeemshaik29) · [LinkedIn](https://www.linkedin.com/in/nayeem-shaik29/)
