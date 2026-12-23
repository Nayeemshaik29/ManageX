# ManageX as a hackathon platform

ManageX started as a role-based task manager. Hackathon mode turns the same roles into a small event platform.

| Hackathon role | ManageX role | What they do |
|---|---|---|
| Organiser (head) | `admin` | Sees the leaderboard, makes people judges, creates tasks, can also review |
| Team captain | `team_leader` | Registers the team, adds members, assigns tasks, submits the project with its live link, reads judge feedback |
| Participant | `team_member` | Sees assigned tasks, marks them complete, gives feedback |
| Judge | `judge` | Opens each team's live project, demo video and code, scores it on four criteria |

## Flow
1. Captains register, create a team and add members.
2. The team works through tasks (priority, deadline, status, feedback).
3. The captain submits: title, description, **live link**, repo link, demo video link. Re-submitting updates it.
4. Judges score each project 1 to 10 on innovation, technical depth, design and impact (max 40) and leave written feedback.
5. The leaderboard ranks projects by average judge score. A public page, `/leaderboard.jsp`, shows it without logging in.

## Design decisions worth explaining
- **One review per judge per project.** A unique key on (submission, judge) means re-scoring updates the old score, so a judge cannot stuff the average.
- **Average of judges, not a sum.** Projects with more judges are not favoured.
- **Only the team's captain can submit for that team.** The server checks it, not just the form.
- **Links are checked.** Only `http` and `https` URLs are accepted and shown, which blocks `javascript:` links, and external links open with `noopener noreferrer`.
- **Roles are enforced on the server** by Spring Security. A participant who opens the judge URL gets a 403.
- **Passwords are hashed (BCrypt)**; forgot-password uses an emailed 6-digit code that expires in 10 minutes and locks after 5 wrong tries.
- **CSRF protection** on every form, and all page text is escaped by Thymeleaf.
- **Config from environment variables**, tables created on first start, deployed as one Docker service.

## Honest framing for an interview
Say what is true: "I built a role-based task manager, migrated it to Spring Boot, and extended it into a hackathon review platform: team registration, task tracking, project submission with live links, judge scoring and a leaderboard." If it was built as a project idea and not run at your institute's event, say "designed for" rather than "used at".

## Ideas for next
Judge assignment per project, a submission deadline that locks edits, score weighting per criterion, CSV export of results, email to teams when scores are published.
