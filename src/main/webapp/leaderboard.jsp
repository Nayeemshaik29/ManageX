<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, daos.HackathonDAO, daos.HackathonDAO.Sub" %>
<% List<Sub> board = new HackathonDAO().leaderboard(); int rank = 0; %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ManageX - Leaderboard</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Fraunces:ital,opsz,wght@0,9..144,600;0,9..144,800;1,9..144,600&family=DM+Sans:wght@400;500;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="css/theme.css">
</head>
<body>
    <nav class="navbar navbar-expand-lg">
        <div class="container-fluid">
            <span class="navbar-brand fw-bold">Hackathon Leaderboard</span>
            <a href="login.jsp" class="btn btn-sm">Log in</a>
        </div>
    </nav>
    <div class="container mt-4 mb-5">
        <div class="card">
            <div class="card-header">Ranked by average judge score (out of 40)</div>
            <div class="table-responsive">
                <table class="table table-hover align-middle">
                    <thead><tr><th>Rank</th><th>Team</th><th>Project</th><th>Score</th><th>Reviews</th><th></th></tr></thead>
                    <tbody>
                    <% if (board.isEmpty()) { %>
                        <tr><td colspan="6" class="text-center py-4">No projects submitted yet.</td></tr>
                    <% } %>
                    <% for (Sub s : board) { boolean scored = s.reviews > 0; if (scored) rank++; %>
                        <tr>
                            <td><strong><%= scored ? String.valueOf(rank) : "-" %></strong></td>
                            <td><%= util.Html.esc(s.teamName) %></td>
                            <td><%= util.Html.esc(s.title) %></td>
                            <td><strong><%= scored ? String.format("%.1f", s.avg) : "Not scored" %></strong></td>
                            <td><%= s.reviews %></td>
                            <td><a href="<%= util.Html.url(s.liveUrl) %>" target="_blank" rel="noopener noreferrer">Live project</a></td>
                        </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</body>
</html>
