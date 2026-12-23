package servlets;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import daos.UserDAO;
import models.User;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String username = trim(request.getParameter("username"));
        String password = request.getParameter("password");
        String fullName = trim(request.getParameter("fullName"));
        String email = trim(request.getParameter("email"));
        String role = request.getParameter("role");

        if (username.isEmpty() || fullName.isEmpty() || email.isEmpty()
                || password == null || password.length() < 6) {
            response.sendRedirect("register.jsp?error=invalid_input");
            return;
        }
        // Self-registration can never create an admin; admins are assigned by an existing admin.
        if (!"team_leader".equals(role)) {
            role = "team_member";
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setRole(role);

        if (userDAO.registerUser(user)) {
            response.sendRedirect("register.jsp?success=1");
        } else {
            response.sendRedirect("register.jsp?error=duplicate");
        }
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
