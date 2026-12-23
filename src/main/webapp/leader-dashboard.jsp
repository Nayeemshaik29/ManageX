<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, daos.TaskDAO, daos.TeamDAO, daos.UserDAO, daos.HackathonDAO, models.Task, models.Team, models.User" %>

<%
    if (session.getAttribute("user") == null || !"team_leader".equals(session.getAttribute("role"))) {
        response.sendRedirect("login.jsp");
        return;
    }
    
    int leaderId = (Integer) session.getAttribute("userId");
    TaskDAO taskDAO = new TaskDAO();
    TeamDAO teamDAO = new TeamDAO();
    UserDAO userDAO = new UserDAO();
    
    List<Team> myTeams = teamDAO.getTeamsByLeader(leaderId);
    List<Task> allTasks = new ArrayList<>();
    for (Team team : myTeams) {
        allTasks.addAll(taskDAO.getTasksByTeamId(team.getTeamId()));
    }
    List<User> teamMembers = userDAO.getUsersByRole("team_member");

    // Replace stream counts with manual counters
    int completedCount = 0;
    int pendingCount = 0;
    for (Task t : allTasks) {
        if ("completed".equals(t.getStatus())) {
            completedCount++;
        } else if ("pending".equals(t.getStatus())) {
            pendingCount++;
        }
    }
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Team Leader Dashboard</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Fraunces:ital,opsz,wght@0,9..144,600;0,9..144,800;1,9..144,600&family=DM+Sans:wght@400;500;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="css/theme.css">
</head>
<body>
    <!-- Navigation -->
    <nav class="navbar navbar-expand-lg navbar-dark">
        <div class="container-fluid">
            <a class="navbar-brand text-white" href="#">Team Leader Dashboard</a>
            <div class="d-flex">
                <span class="navbar-text text-white me-3">
                    Welcome, <%= util.Html.esc((session.getAttribute("fullName"))) %>
                </span>
                <a href="logout" class="btn btn-outline-light btn-sm">Logout</a>
            </div>
        </div>
    </nav>
    
    <div class="container-fluid mt-4">
        <!-- Success/Error Messages -->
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
        
        <!-- Statistics Cards -->
        <div class="row mb-4">
            <div class="col-md-3">
                <div class="card text-white">
                    <div class="card-body">
                        <h5 class="card-title">My Teams</h5>
                        <h2><%= util.Html.esc((myTeams.size())) %></h2>
                    </div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="card text-white">
                    <div class="card-body">
                        <h5 class="card-title">Total Tasks</h5>
                        <h2><%= util.Html.esc((allTasks.size())) %></h2>
                    </div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="card text-white">
                    <div class="card-body">
                        <h5 class="card-title">Completed</h5>
                        <h2><%= util.Html.esc((completedCount)) %></h2>
                    </div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="card text-white">
                    <div class="card-body">
                        <h5 class="card-title">Pending</h5>
                        <h2><%= util.Html.esc((pendingCount)) %></h2>
                    </div>
                </div>
            </div>
        </div>
        
        <% HackathonDAO hdao = new HackathonDAO(); %>
        <% if (!myTeams.isEmpty()) { %>
        <h2 class="mb-3">Project submissions</h2>
        <div class="row">
            <% for (Team team : myTeams) { HackathonDAO.Sub sub = hdao.findByTeam(team.getTeamId()); %>
            <div class="col-lg-6 mb-4">
                <div class="card h-100">
                    <div class="card-header"><%= util.Html.esc(team.getTeamName()) %><%= sub == null ? " (not submitted yet)" : "" %></div>
                    <div class="card-body">
                        <form action="submission" method="post">
                            <input type="hidden" name="teamId" value="<%= team.getTeamId() %>">
                            <div class="mb-3"><label class="form-label" for="pt<%= team.getTeamId() %>">Project title</label><input class="form-control" id="pt<%= team.getTeamId() %>" name="title" maxlength="150" required value="<%= sub == null ? "" : util.Html.esc(sub.title) %>"></div>
                            <div class="mb-3"><label class="form-label" for="pd<%= team.getTeamId() %>">What it does</label><textarea class="form-control" id="pd<%= team.getTeamId() %>" name="description" rows="3"><%= sub == null ? "" : util.Html.esc(sub.description) %></textarea></div>
                            <div class="mb-3"><label class="form-label" for="pl<%= team.getTeamId() %>">Live link</label><input class="form-control" id="pl<%= team.getTeamId() %>" name="liveUrl" type="url" placeholder="https://" required value="<%= sub == null ? "" : util.Html.esc(sub.liveUrl) %>"></div>
                            <div class="mb-3"><label class="form-label" for="pr<%= team.getTeamId() %>">Code repository (optional)</label><input class="form-control" id="pr<%= team.getTeamId() %>" name="repoUrl" type="url" placeholder="https://github.com/..." value="<%= sub == null ? "" : util.Html.esc(sub.repoUrl) %>"></div>
                            <div class="mb-3"><label class="form-label" for="pv<%= team.getTeamId() %>">Demo video (optional)</label><input class="form-control" id="pv<%= team.getTeamId() %>" name="demoUrl" type="url" placeholder="https://" value="<%= sub == null ? "" : util.Html.esc(sub.demoUrl) %>"></div>
                            <button type="submit" class="btn btn-success w-100"><%= sub == null ? "Submit project" : "Update submission" %></button>
                        </form>
                        <% if (sub != null) { List<HackathonDAO.Review> revs = hdao.reviewsFor(sub.id); %>
                            <hr>
                            <h6>Judge feedback</h6>
                            <% if (revs.isEmpty()) { %><p class="text-muted mb-0">No reviews yet.</p><% } %>
                            <% for (HackathonDAO.Review r : revs) { %>
                                <p class="mb-2"><strong><%= util.Html.esc(r.judgeName) %></strong>: <%= r.total() %>/40<br><span class="text-muted"><%= util.Html.esc(r.comments) %></span></p>
                            <% } %>
                        <% } %>
                    </div>
                </div>
            </div>
            <% } %>
        </div>
        <% } %>

        <div class="row">
            <!-- Create Team Form -->
            <div class="col-md-6 mb-4">
                <div class="card">
                    <div class="card-header text-white">
                        <h5 class="mb-0">Create New Team</h5>
                    </div>
                    <div class="card-body">
                        <form action="teamleader" method="post">
                            <input type="hidden" name="action" value="createTeam">
                            <div class="mb-3">
                                <label class="form-label">Team Name</label>
                                <input type="text" class="form-control" name="teamName" required>
                            </div>
                            <button type="submit" class="btn text-white w-100">Create Team</button>
                        </form>
                        
                        <hr>
                        
                        <h6>My Teams:</h6>
                        <ul class="list-group">
                            <% for (Team team : myTeams) { %>
                                <li class="list-group-item">
                                    <strong><%= util.Html.esc((team.getTeamName())) %></strong>
                                    <button class="btn btn-sm float-end text-white"
                                            data-bs-toggle="modal" 
                                            data-bs-target="#addMemberModal<%= util.Html.esc((team.getTeamId())) %>">
                                        Add Member
                                    </button>
                                </li>
                                
                                <!-- Add Member Modal -->
                                <div class="modal fade" id="addMemberModal<%= util.Html.esc((team.getTeamId())) %>" tabindex="-1">
                                    <div class="modal-dialog">
                                        <div class="modal-content">
                                            <div class="modal-header text-white">
                                                <h5 class="modal-title">Add Member to <%= util.Html.esc((team.getTeamName())) %></h5>
                                                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                                            </div>
                                            <form action="teamleader" method="post">
                                                <div class="modal-body">
                                                    <input type="hidden" name="action" value="addMember">
                                                    <input type="hidden" name="teamId" value="<%= util.Html.esc((team.getTeamId())) %>">
                                                    <div class="mb-3">
                                                        <label class="form-label">Select Member</label>
                                                        <select class="form-select" name="memberId" required>
                                                            <option value="">Choose a member</option>
                                                            <% for (User member : teamMembers) { %>
                                                                <option value="<%= util.Html.esc((member.getUserId())) %>">
                                                                    <%= util.Html.esc((member.getFullName())) %>
                                                                </option>
                                                            <% } %>
                                                        </select>
                                                    </div>
                                                </div>
                                                <div class="modal-footer">
                                                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
                                                    <button type="submit" class="btn text-white">Add Member</button>
                                                </div>
                                            </form>
                                        </div>
                                    </div>
                                </div>
                            <% } %>
                        </ul>
                    </div>
                </div>
            </div>
            
            <!-- Give Feedback Form -->
            <div class="col-md-6 mb-4">
                <div class="card">
                    <div class="card-header text-white">
                        <h5 class="mb-0">Give Feedback</h5>
                    </div>
                    <div class="card-body">
                        <form action="teamleader" method="post">
                            <input type="hidden" name="action" value="giveFeedback">
                            <div class="mb-3">
                                <label class="form-label">Select Task</label>
                                <select class="form-select" name="taskId" required>
                                    <option value="">Choose a task</option>
                                    <% for (Task task : allTasks) { %>
                                        <option value="<%= util.Html.esc((task.getTaskId())) %>">
                                            <%= util.Html.esc((task.getTitle())) %> - <%= util.Html.esc((task.getStatus())) %>
                                        </option>
                                    <% } %>
                                </select>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">Feedback</label>
                                <textarea class="form-control" name="feedbackText" rows="4" required></textarea>
                            </div>
                            <button type="submit" class="btn text-white w-100">Submit Feedback</button>
                        </form>
                    </div>
                </div>
            </div>
        </div>
        
        <!-- Tasks Table -->
        <div class="card">
            <div class="card-header text-white">
                <h5 class="mb-0">Team Tasks & Progress</h5>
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
                                <th>Start Date</th>
                                <th>Deadline</th>
                                <th>Actions</th>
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
                                    <td><%= util.Html.esc((task.getStartDate())) %></td>
                                    <td><%= util.Html.esc((task.getDeadline())) %></td>
                                    <td>
                                        <button class="btn btn-sm text-white"
                                                data-bs-toggle="modal" 
                                                data-bs-target="#priorityModal<%= util.Html.esc((task.getTaskId())) %>">
                                            Set Priority
                                        </button>
                                        <button class="btn btn-sm text-white"
                                                data-bs-toggle="modal" 
                                                data-bs-target="#datesModal<%= util.Html.esc((task.getTaskId())) %>">
                                            Set Dates
                                        </button>
                                    </td>
                                </tr>
                                
                                <!-- Priority Modal -->
                                <div class="modal fade" id="priorityModal<%= util.Html.esc((task.getTaskId())) %>" tabindex="-1">
                                    <div class="modal-dialog">
                                        <div class="modal-content">
                                            <div class="modal-header text-white">
                                                <h5 class="modal-title">Set Priority: <%= util.Html.esc((task.getTitle())) %></h5>
                                                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                                            </div>
                                            <form action="teamleader" method="post">
                                                <div class="modal-body">
                                                    <input type="hidden" name="action" value="setPriority">
                                                    <input type="hidden" name="taskId" value="<%= util.Html.esc((task.getTaskId())) %>">
                                                    <div class="mb-3">
                                                        <label class="form-label">Priority Level</label>
                                                        <select class="form-select" name="priority" required>
                                                            <option value="low" <%= util.Html.esc(("low".equals(task.getPriority()) ? "selected" : "")) %>>Low</option>
                                                            <option value="medium" <%= util.Html.esc(("medium".equals(task.getPriority()) ? "selected" : "")) %>>Medium</option>
                                                            <option value="high" <%= util.Html.esc(("high".equals(task.getPriority()) ? "selected" : "")) %>>High</option>
                                                            <option value="critical" <%= util.Html.esc(("critical".equals(task.getPriority()) ? "selected" : "")) %>>Critical</option>
                                                        </select>
                                                    </div>
                                                </div>
                                                <div class="modal-footer">
                                                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
                                                    <button type="submit" class="btn text-white">Update Priority</button>
                                                </div>
                                            </form>
                                        </div>
                                    </div>
                                </div>
                                
                                <!-- Dates Modal -->
                                <div class="modal fade" id="datesModal<%= util.Html.esc((task.getTaskId())) %>" tabindex="-1">
                                    <div class="modal-dialog">
                                        <div class="modal-content">
                                            <div class="modal-header text-white">
                                                <h5 class="modal-title">Set Dates: <%= util.Html.esc((task.getTitle())) %></h5>
                                                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                                            </div>
                                            <form action="teamleader" method="post">
                                                <div class="modal-body">
                                                    <input type="hidden" name="action" value="setDates">
                                                    <input type="hidden" name="taskId" value="<%= util.Html.esc((task.getTaskId())) %>">
                                                    <div class="mb-3">
                                                        <label class="form-label">Start Date</label>
                                                        <input type="date" class="form-control" name="startDate" 
                                                               value="<%= util.Html.esc((task.getStartDate())) %>" required>
                                                    </div>
                                                    <div class="mb-3">
                                                        <label class="form-label">Deadline</label>
                                                        <input type="date" class="form-control" name="deadline" 
                                                               value="<%= util.Html.esc((task.getDeadline())) %>" required>
                                                    </div>
                                                </div>
                                                <div class="modal-footer">
                                                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
                                                    <button type="submit" class="btn text-white">Update Dates</button>
                                                </div>
                                            </form>
                                        </div>
                                    </div>
                                </div>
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