<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>ManageX - Register</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Fraunces:ital,opsz,wght@0,9..144,600;0,9..144,800;1,9..144,600&family=DM+Sans:wght@400;500;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="css/theme.css">
</head>
<body>
    <main class="auth">
        <section class="auth-art">
            <span class="eyebrow">Create your account</span>
            <h1>Join the <em>team</em>.</h1>
            <p>Pick team member or team leader. Admins are assigned by an existing admin.</p>
            <div class="shape" aria-hidden="true"></div>
        </section>
        <section class="auth-form">
            <div class="card animate-fade-in">
                <div class="card-header">Register for ManageX</div>
                <div class="card-body p-4">
                    <!-- Error messages -->
                        <% String error = request.getParameter("error"); %>
<% if (error != null) { %>
    <div class="alert alert-danger alert-dismissible fade show">
        <% if ("duplicate".equals(error)) { %>
            That username or email is already taken. Try another.
        <% } else if ("insert_failed".equals(error)) { %>
            Registration failed. Please try again.
        <% } else if ("db_error".equals(error)) { %>
            Database error occurred. Contact admin.
        <% } else { %>
            Check that every field is filled in and the password has 6 or more characters.
        <% } %>
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
<% } %>


                        <!-- Success message -->
                        <% if ("1".equals(request.getParameter("success"))) { %>
                            <div class="alert alert-success alert-dismissible fade show">
                                Registration successful! You can now 
                                <a href="login.jsp" class="text-success fw-bold">Login</a>.
                                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                            </div>
                        <% } %>

                        <!-- Registration Form -->
                        <form action="register" method="post">
                            <div class="mb-3">
                                <label for="fullName" class="form-label">Full Name</label>
                                <input type="text" class="form-control" id="fullName" name="fullName" required>
                            </div>
                            <div class="mb-3">
                                <label for="username" class="form-label">Username</label>
                                <input type="text" class="form-control" id="username" name="username" required>
                            </div>
                            <div class="mb-3">
                                <label for="email" class="form-label">Email</label>
                                <input type="email" class="form-control" id="email" name="email" required>
                            </div>
                            <div class="mb-3">
                                <label for="role" class="form-label">Role</label>
                                <select class="form-select" id="role" name="role" required>
                                    <option value="">-- Select Role --</option>
                                   
                                    <option value="team_leader">Team Leader</option>
                                    <option value="team_member">Team Member</option>
                                </select>
                            </div>
                            <div class="mb-4">
                                <label for="password" class="form-label">Password</label>
                                <input type="password" class="form-control" id="password" name="password" required minlength="6">
                            </div>
                            <button type="submit" class="btn btn-success w-100 mb-3">Register</button>
                        </form>

                        <p class="text-center mt-3 mb-0">Already registered? <a href="login.jsp">Log in</a></p>
                </div>
            </div>
        </section>
    </main>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
