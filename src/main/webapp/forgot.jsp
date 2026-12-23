<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ManageX - Forgot password</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Fraunces:ital,opsz,wght@0,9..144,600;0,9..144,800;1,9..144,600&family=DM+Sans:wght@400;500;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="css/theme.css">
</head>
<body>
    <main class="auth">
        <section class="auth-art">
            <span class="eyebrow">Reset your password</span>
            <h1>Locked <em>out</em>?</h1>
            <p>Enter the email on your account and we will send a 6-digit code.</p>
            <div class="shape" aria-hidden="true"></div>
        </section>
        <section class="auth-form">
            <div class="card animate-fade-in">
                <div class="card-header">Forgot password</div>
                <div class="card-body p-4">
                    <% String err = request.getParameter("error"); %>
                    <% if (err != null) { %>
                        <div class="alert alert-danger" role="alert">
                            <% if ("invalid_email".equals(err)) { %>Enter a valid email address.
                            <% } else if ("code_expired".equals(err)) { %>That code expired or was used up. Ask for a new one.
                            <% } else { %>Start again by entering your email.<% } %>
                        </div>
                    <% } %>
                    <form action="forgot" method="post">
                        <input type="hidden" name="action" value="send">
                        <div class="mb-4">
                            <label for="email" class="form-label">Account email</label>
                            <input type="email" class="form-control" id="email" name="email" required autofocus>
                        </div>
                        <button type="submit" class="btn btn-primary w-100 mb-3">Email me a code</button>
                    </form>
                    <p class="text-center mb-0"><a href="login.jsp">Back to log in</a></p>

                </div>
            </div>
        </section>
    </main>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
