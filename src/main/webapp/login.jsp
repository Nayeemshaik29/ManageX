<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ManageX - Login</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Fraunces:ital,opsz,wght@0,9..144,600;0,9..144,800;1,9..144,600&family=DM+Sans:wght@400;500;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="css/theme.css">
</head>
<body>
    <main class="auth">
        <section class="auth-art">
            <span class="eyebrow">Task management, by role</span>
            <h1>Tasks that <em>finish</em>.</h1>
            <p>One place for admins, team leaders and members to assign work, track deadlines and leave feedback.</p>
            <div class="shape" aria-hidden="true"></div>
        </section>
        <section class="auth-form">
            <div class="card animate-fade-in">
                <div class="card-header">Sign in to ManageX</div>
                <div class="card-body p-4">
                    <% if (request.getParameter("error") != null) { %>
                        <div class="alert alert-danger alert-dismissible fade show" role="alert">
                            <% if ("invalid_credentials".equals(request.getParameter("error"))) { %>
                                Wrong username or password. Check both and try again.
                            <% } else { %>
                                Something went wrong. Please try again.
                            <% } %>
                            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                        </div>
                    <% } %>
                    <% if (request.getParameter("message") != null) { %>
                        <div class="alert alert-success alert-dismissible fade show" role="alert">
                            <%= "password_reset".equals(request.getParameter("message")) ? "Password changed. Log in with your new password." : "You have been logged out." %>
                            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                        </div>
                    <% } %>
                    <form action="login" method="post">
                        <div class="mb-3">
                            <label for="username" class="form-label">Username</label>
                            <input type="text" class="form-control" id="username" name="username" required autofocus>
                        </div>
                        <div class="mb-4">
                            <label for="password" class="form-label">Password</label>
                            <input type="password" class="form-control" id="password" name="password" required>
                        </div>
                        <button type="submit" class="btn btn-primary w-100 mb-3">Log in</button>
                        <p class="text-center"><a href="forgot.jsp">Forgot your password?</a></p>
                    </form>
                    <p class="text-center mb-2"><a href="leaderboard.jsp">View the live leaderboard</a></p>
                    <p class="text-center mb-0">New here? <a href="register.jsp">Create an account</a></p>
                </div>
            </div>
        </section>
    </main>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
