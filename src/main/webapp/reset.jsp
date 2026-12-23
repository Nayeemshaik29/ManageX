<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ManageX - Enter code</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Fraunces:ital,opsz,wght@0,9..144,600;0,9..144,800;1,9..144,600&family=DM+Sans:wght@400;500;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="css/theme.css">
</head>
<body>
    <main class="auth">
        <section class="auth-art">
            <span class="eyebrow">Check your email</span>
            <h1>Almost <em>in</em>.</h1>
            <p>Type the code from the email and choose a new password.</p>
            <div class="shape" aria-hidden="true"></div>
        </section>
        <section class="auth-form">
            <div class="card animate-fade-in">
                <div class="card-header">Enter code</div>
                <div class="card-body p-4">
                    <% String err = request.getParameter("error"); %>
                    <% if ("1".equals(request.getParameter("sent"))) { %>
                        <div class="alert alert-success" role="alert">If that email has an account, a 6-digit code is on its way. It works for 10 minutes.</div>
                    <% } %>
                    <% if (err != null) { %>
                        <div class="alert alert-danger" role="alert">
                            <% if ("wrong_code".equals(err)) { %>That code is not right. Check the email and try again.
                            <% } else if ("short_password".equals(err)) { %>Use a password with at least 6 characters.
                            <% } else { %>Something went wrong. Please try again.<% } %>
                        </div>
                    <% } %>
                    <form action="forgot" method="post">
                        <input type="hidden" name="action" value="reset">
                        <div class="mb-3">
                            <label for="otp" class="form-label">6-digit code</label>
                            <input type="text" class="form-control" id="otp" name="otp" required inputmode="numeric" pattern="[0-9]{6}" maxlength="6" autocomplete="one-time-code" autofocus>
                        </div>
                        <div class="mb-4">
                            <label for="newPassword" class="form-label">New password</label>
                            <input type="password" class="form-control" id="newPassword" name="newPassword" required minlength="6" autocomplete="new-password">
                        </div>
                        <button type="submit" class="btn btn-primary w-100 mb-3">Set new password</button>
                    </form>
                    <p class="text-center mb-0"><a href="forgot.jsp">Send a new code</a> &middot; <a href="login.jsp">Log in</a></p>

                </div>
            </div>
        </section>
    </main>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
