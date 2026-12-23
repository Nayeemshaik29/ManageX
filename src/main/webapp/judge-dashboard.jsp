<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, daos.HackathonDAO, daos.HackathonDAO.Sub" %>
<%
    Object role = session.getAttribute("role");
    if (session.getAttribute("user") == null || (!"judge".equals(role) && !"admin".equals(role))) {
        response.sendRedirect("login.jsp");
        return;
    }
    int judgeId = (Integer) session.getAttribute("userId");
    List<Sub> subs = new HackathonDAO().listSubmissions(judgeId);
    int mine = 0;
    for (Sub s : subs) if (s.reviewedByMe) mine++;
    boolean isAdmin = "admin".equals(role);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ManageX - Judge Dashboard</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Fraunces:ital,opsz,wght@0,9..144,600;0,9..144,800;1,9..144,600&family=DM+Sans:wght@400;500;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="css/theme.css">
</head>
<body>
    <nav class="navbar navbar-expand-lg">
        <div class="container-fluid">
            <span class="navbar-brand fw-bold"><%= isAdmin ? "Review Submissions" : "Judge Dashboard" %></span>
            <span class="navbar-text me-3">Welcome, <strong><%= util.Html.esc(session.getAttribute("fullName")) %></strong></span>
            <div class="d-flex gap-2">
                <% if (isAdmin) { %><a href="admin-dashboard.jsp" class="btn btn-sm">Admin</a><% } %>
                <a href="leaderboard.jsp" class="btn btn-sm">Leaderboard</a>
                <a href="logout" class="btn btn-sm">Logout</a>
            </div>
        </div>
    </nav>

    <div class="container-fluid mt-4">
        <% if (request.getParameter("success") != null) { %>
            <div class="alert alert-success">Your scores are saved.</div>
        <% } %>
        <% if (request.getParameter("error") != null) { %>
            <div class="alert alert-danger">Could not save. Every score must be a whole number from 1 to 10.</div>
        <% } %>

        <div class="row mb-4">
            <div class="col-md-3 mb-3"><div class="card text-white h-100"><div class="card-body"><h6 class="card-title text-uppercase">Submissions</h6><h1 class="display-4 mb-0"><%= subs.size() %></h1></div></div></div>
            <div class="col-md-3 mb-3"><div class="card text-white h-100"><div class="card-body"><h6 class="card-title text-uppercase">Reviewed by you</h6><h1 class="display-4 mb-0"><%= mine %></h1></div></div></div>
            <div class="col-md-3 mb-3"><div class="card text-white h-100"><div class="card-body"><h6 class="card-title text-uppercase">Still to review</h6><h1 class="display-4 mb-0"><%= subs.size() - mine %></h1></div></div></div>
            <div class="col-md-3 mb-3"><div class="card text-white h-100"><div class="card-body"><h6 class="card-title text-uppercase">Max score</h6><h1 class="display-4 mb-0">40</h1></div></div></div>
        </div>

        <% if (subs.isEmpty()) { %>
            <div class="card"><div class="card-body"><h5>No projects yet</h5><p class="mb-0 text-muted">Teams appear here as soon as their leader submits a project.</p></div></div>
        <% } %>

        <div class="row">
        <% for (Sub s : subs) { %>
            <div class="col-lg-6 mb-4">
                <div class="card h-100">
                    <div class="card-header d-flex justify-content-between align-items-center">
                        <span><%= util.Html.esc(s.title) %></span>
                        <span class="badge <%= s.reviewedByMe ? "bg-success" : "bg-warning" %>"><%= s.reviewedByMe ? "Reviewed" : "To review" %></span>
                    </div>
                    <div class="card-body">
                        <p class="mb-1"><strong><%= util.Html.esc(s.teamName) %></strong> &middot; led by <%= util.Html.esc(s.leaderName) %> &middot; <%= s.teamSize %> people</p>
                        <p class="text-muted"><%= util.Html.esc(s.description) %></p>
                        <div class="d-flex flex-wrap gap-2 mb-3">
                            <a class="btn btn-sm btn-primary" href="<%= util.Html.url(s.liveUrl) %>" target="_blank" rel="noopener noreferrer">Open live project</a>
                            <% if (s.demoUrl != null && !s.demoUrl.isEmpty()) { %><a class="btn btn-sm" href="<%= util.Html.url(s.demoUrl) %>" target="_blank" rel="noopener noreferrer">Watch demo</a><% } %>
                            <% if (s.repoUrl != null && !s.repoUrl.isEmpty()) { %><a class="btn btn-sm" href="<%= util.Html.url(s.repoUrl) %>" target="_blank" rel="noopener noreferrer">View code</a><% } %>
                        </div>
                        <form action="review" method="post">
                            <input type="hidden" name="submissionId" value="<%= s.id %>">
                            <div class="row g-2 mb-2">
                                <div class="col-6 col-md-3"><label class="form-label" for="i<%= s.id %>">Innovation</label><input class="form-control" id="i<%= s.id %>" name="innovation" type="number" min="1" max="10" required value="<%= s.reviewedByMe ? s.innovation : "" %>"></div>
                                <div class="col-6 col-md-3"><label class="form-label" for="t<%= s.id %>">Technical</label><input class="form-control" id="t<%= s.id %>" name="technical" type="number" min="1" max="10" required value="<%= s.reviewedByMe ? s.technical : "" %>"></div>
                                <div class="col-6 col-md-3"><label class="form-label" for="d<%= s.id %>">Design</label><input class="form-control" id="d<%= s.id %>" name="design" type="number" min="1" max="10" required value="<%= s.reviewedByMe ? s.design : "" %>"></div>
                                <div class="col-6 col-md-3"><label class="form-label" for="m<%= s.id %>">Impact</label><input class="form-control" id="m<%= s.id %>" name="impact" type="number" min="1" max="10" required value="<%= s.reviewedByMe ? s.impact : "" %>"></div>
                            </div>
                            <div class="mb-3"><label class="form-label" for="c<%= s.id %>">Feedback for the team</label><textarea class="form-control" id="c<%= s.id %>" name="comments" rows="2"><%= util.Html.esc(s.myComments) %></textarea></div>
                            <button type="submit" class="btn btn-success w-100"><%= s.reviewedByMe ? "Update my scores" : "Save my scores" %></button>
                        </form>
                    </div>
                </div>
            </div>
        <% } %>
        </div>
    </div>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
