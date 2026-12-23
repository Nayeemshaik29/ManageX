<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, models.*, daos.*" %>
<%
    if (session.getAttribute("user") == null || !"admin".equals(session.getAttribute("role"))) {
        response.sendRedirect("login.jsp");
        return;
    }
    TaskDAO taskDAO = new TaskDAO();
    UserDAO userDAO = new UserDAO();
    TeamDAO teamDAO = new TeamDAO();
    
    List<Task> allTasks = taskDAO.getAllTasks();
    List<User> allUsers = userDAO.getAllUsers();
    List<User> teamMembers = userDAO.getUsersByRole("team_member");
    List<Team> allTeams = teamDAO.getAllTeams();
    List<HackathonDAO.Sub> board = new HackathonDAO().leaderboard();
    int boardRank = 0;
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Fraunces:ital,opsz,wght@0,9..144,600;0,9..144,800;1,9..144,600&family=DM+Sans:wght@400;500;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="css/theme.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.5/font/bootstrap-icons.css">

</head>
<body>
    <header class="dashboard-header">
        <div class="overlay"></div>
        <div class="container py-4 text-center text-white">
            <h1 class="fw-bold"><i class="bi bi-speedometer2"></i> Admin Dashboard</h1>
            <p class="mb-0">Welcome, <%= util.Html.esc((session.getAttribute("fullName"))) %></p>
            <a href="logout" class="btn btn-outline-light btn-sm mt-2">Logout</a>
        </div>
    </header>

    <div class="container-fluid mt-4">
        <% if (request.getParameter("success") != null) { %>
            <div class="alert alert-success alert-dismissible fade show" role="alert">
                Operation completed successfully!
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        <% } %>
        <% if (request.getParameter("error") != null) { %>
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                Operation failed. Please try again.
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        <% } %>

        <div class="row mb-4">
            <div class="col-md-3">
                <div class="card shadow-sm">
                    <div class="card-body">
                        <h5 class="card-title"><i class="bi bi-list-task"></i> Total Tasks</h5>
                        <h2><%= util.Html.esc((allTasks.size())) %></h2>
                    </div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="card shadow-sm">
                    <div class="card-body">
                        <h5 class="card-title"><i class="bi bi-people"></i> Total Users</h5>
                        <h2><%= util.Html.esc((allUsers.size())) %></h2>
                    </div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="card shadow-sm">
                    <div class="card-body">
                        <h5 class="card-title"><i class="bi bi-diagram-3"></i> Total Teams</h5>
                        <h2><%= util.Html.esc((allTeams.size())) %></h2>
                    </div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="card shadow-sm">
                    <div class="card-body">
                        <h5 class="card-title"><i class="bi bi-person-badge"></i> Team Members</h5>
                        <h2><%= util.Html.esc((teamMembers.size())) %></h2>
                    </div>
                </div>
            </div>
        </div>

        <div class="card mb-4">
            <div class="card-header d-flex justify-content-between align-items-center">
                <span>Hackathon leaderboard</span>
                <span><a href="judge-dashboard.jsp" class="btn btn-sm">Review projects</a> <a href="leaderboard.jsp" class="btn btn-sm" target="_blank" rel="noopener">Public page</a></span>
            </div>
            <div class="table-responsive">
                <table class="table table-hover align-middle">
                    <thead><tr><th>Rank</th><th>Team</th><th>Project</th><th>Avg score /40</th><th>Reviews</th><th>Links</th></tr></thead>
                    <tbody>
                    <% if (board.isEmpty()) { %><tr><td colspan="6" class="text-center py-3">No submissions yet. Team leaders submit from their dashboard.</td></tr><% } %>
                    <% for (HackathonDAO.Sub b : board) { boolean scored = b.reviews > 0; if (scored) boardRank++; %>
                        <tr>
                            <td><strong><%= scored ? String.valueOf(boardRank) : "-" %></strong></td>
                            <td><%= util.Html.esc(b.teamName) %></td>
                            <td><%= util.Html.esc(b.title) %></td>
                            <td><%= scored ? String.format("%.1f", b.avg) : "Not scored" %></td>
                            <td><%= b.reviews %></td>
                            <td><a href="<%= util.Html.url(b.liveUrl) %>" target="_blank" rel="noopener noreferrer">Live</a><% if (b.repoUrl != null && !b.repoUrl.isEmpty()) { %> &middot; <a href="<%= util.Html.url(b.repoUrl) %>" target="_blank" rel="noopener noreferrer">Code</a><% } %></td>
                        </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        </div>

        <div class="row">
            <div class="col-md-6 mb-4">
                <div class="card shadow-sm">
                    <div class="card-header">
                        <h5 class="mb-0"><i class="bi bi-plus-circle"></i> Add New Task</h5>
                    </div>
                    <div class="card-body">
                        <form action="admin" method="post">
                            <input type="hidden" name="action" value="addTask">
                            <div class="mb-3">
                                <label class="form-label">Task Title</label>
                                <input type="text" class="form-control" name="title" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">Description</label>
                                <textarea class="form-control" name="description" rows="3" required></textarea>
                            </div>
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label class="form-label">Priority</label>
                                    <select class="form-select" name="priority" required>
                                        <option value="low">Low</option>
                                        <option value="medium" selected>Medium</option>
                                        <option value="high">High</option>
                                        <option value="critical">Critical</option>
                                    </select>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label class="form-label">Assign To</label>
                                    <select class="form-select" name="assignedTo" required>
                                        <option value="">Select Member</option>
                                        <% for (User member : teamMembers) { %>
                                            <option value="<%= util.Html.esc((member.getUserId())) %>"><%= util.Html.esc((member.getFullName())) %></option>
                                        <% } %>
                                    </select>
                                </div>
                            </div>
                            <div class="row">
                                <div class="col-md-4 mb-3">
                                    <label class="form-label">Team</label>
                                    <select class="form-select" name="teamId" required>
                                        <option value="">Select Team</option>
                                        <% for (Team team : allTeams) { %>
                                            <option value="<%= util.Html.esc((team.getTeamId())) %>"><%= util.Html.esc((team.getTeamName())) %></option>
                                        <% } %>
                                    </select>
                                </div>
                                <div class="col-md-4 mb-3">
                                    <label class="form-label">Start Date</label>
                                    <input type="date" class="form-control" name="startDate" required>
                                </div>
                                <div class="col-md-4 mb-3">
                                    <label class="form-label">Deadline</label>
                                    <input type="date" class="form-control" name="deadline" required>
                                </div>
                            </div>
                            <button type="submit" class="btn btn-primary w-100">Add Task</button>
                        </form>
                    </div>
                </div>
            </div>

            <div class="col-md-6 mb-4">
                <div class="card shadow-sm">
                    <div class="card-header bg-success text-white">
                        <h5 class="mb-0"><i class="bi bi-person-lines-fill"></i> Assign/Change User Role</h5>
                    </div>
                    <div class="card-body">
                        <form action="admin" method="post">
                            <input type="hidden" name="action" value="assignRole">
                            <div class="mb-3">
                                <label class="form-label">Select User</label>
                                <select class="form-select" name="userId" required>
                                    <option value="">Choose a user</option>
                                    <% for (User user : allUsers) { 
                                        if (user.getUserId() != 1) { %>
                                        <option value="<%= util.Html.esc((user.getUserId())) %>">
                                            <%= util.Html.esc((user.getFullName())) %> (<%= util.Html.esc((user.getRole())) %>)
                                        </option>
                                    <% }} %>
                                </select>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">New Role</label>
                                <select class="form-select" name="newRole" required>
                                    <option value="team_leader">Team Leader</option>
                                    <option value="team_member">Team Member</option>
                                    <option value="judge">Judge</option>
                                </select>
                            </div>
                            <button type="submit" class="btn btn-success w-100">Assign Role</button>
                        </form>
                    </div>
                </div>
            </div>
        </div>

        <div class="card shadow-sm">
            <div class="card-header">
                <h5 class="mb-0 text-white"><i class="bi bi-table"></i> All Tasks</h5>
            </div>
            <div class="card-body">
                <div class="table-responsive">
                    <table class="table table-hover">
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Title</th>
                                <th>Priority</th>
                                <th>Status</th>
                                <th>Assigned To</th>
                                <th>Team</th>
                                <th>Deadline</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (Task task : allTasks) { %>
                                <tr>
                                    <td><%= util.Html.esc((task.getTaskId())) %></td>
                                    <td><%= util.Html.esc((task.getTitle())) %></td>
                                    <td>
                                        <span class="badge bg-<%= util.Html.esc((getPriorityClass(task.getPriority()))) %>">
                                            <%= util.Html.esc((task.getPriority().toUpperCase())) %>
                                        </span>
                                    </td>
                                    <td>
                                        <span class="badge bg-<%= util.Html.esc((getStatusClass(task.getStatus()))) %>">
                                            <%= util.Html.esc((task.getStatus().replace("_", " ").toUpperCase())) %>
                                        </span>
                                    </td>
                                    <td><%= util.Html.esc((task.getAssignedToName() != null ? task.getAssignedToName() : "Unassigned")) %></td>
                                    <td><%= util.Html.esc((task.getTeamName() != null ? task.getTeamName() : "No Team")) %></td>
                                    <td><%= util.Html.esc((task.getDeadline())) %></td>
                                    <td>
                                        <form action="admin" method="post" style="display:inline;">
                                            <input type="hidden" name="action" value="deleteTask">
                                            <input type="hidden" name="taskId" value="<%= util.Html.esc((task.getTaskId())) %>">
                                            <button type="submit" class="btn btn-danger btn-sm" 
                                                    onclick="return confirm('Are you sure?')">Delete</button>
                                        </form>
                                    </td>
                                </tr>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>

    <%!
        String getPriorityClass(String priority) {
            switch(priority.toLowerCase()) {
                case "critical": return "danger";
                case "high": return "warning";
                case "medium": return "info";
                case "low": return "secondary";
                default: return "secondary";
            }
        }
        String getStatusClass(String status) {
            switch(status.toLowerCase()) {
                case "completed": return "success";
                case "in_progress": return "primary";
                case "pending": return "warning";
                default: return "secondary";
            }
        }
    %>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
