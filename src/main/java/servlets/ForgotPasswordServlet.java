package servlets;

import java.io.IOException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import daos.DatabaseConnection;
import org.mindrot.jbcrypt.BCrypt;
import util.Mailer;

/**
 * Password reset by email code.
 *  POST /forgot  action=send   : emails a 6-digit code (always answers the same, so emails are not leaked)
 *  POST /forgot  action=reset  : checks the code and sets a new password
 */
@WebServlet("/forgot")
public class ForgotPasswordServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final int MAX_ATTEMPTS = 5;
    private static final long TTL_MS = 10 * 60 * 1000L;
    private static final long RESEND_GAP_MS = 60 * 1000L;
    private final SecureRandom random = new SecureRandom();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        if ("send".equals(action)) {
            send(req, resp);
        } else if ("reset".equals(action)) {
            reset(req, resp);
        } else {
            resp.sendRedirect("forgot.jsp");
        }
    }

    private void send(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String email = req.getParameter("email") == null ? "" : req.getParameter("email").trim().toLowerCase();
        if (email.isEmpty() || !email.contains("@")) {
            resp.sendRedirect("forgot.jsp?error=invalid_email");
            return;
        }
        HttpSession session = req.getSession(true);
        session.setAttribute("resetEmail", email);
        try (Connection c = DatabaseConnection.getConnection()) {
            boolean exists;
            try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM users WHERE LOWER(email)=?")) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) { exists = rs.next(); }
            }
            if (exists && !recentlySent(c, email)) {
                String otp = String.format("%06d", random.nextInt(1_000_000));
                try (PreparedStatement ps = c.prepareStatement(
                        "REPLACE INTO password_resets (email, otp_hash, expires_at, attempts) VALUES (?,?,?,0)")) {
                    ps.setString(1, email);
                    ps.setString(2, BCrypt.hashpw(otp, BCrypt.gensalt(8)));
                    ps.setTimestamp(3, new Timestamp(System.currentTimeMillis() + TTL_MS));
                    ps.executeUpdate();
                }
                Mailer.send(email, "Your ManageX password reset code",
                        "Your ManageX code is " + otp + ".\n\nIt works for 10 minutes. "
                        + "If you did not ask for it, ignore this email and your password stays the same.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        resp.sendRedirect("reset.jsp?sent=1");
    }

    private boolean recentlySent(Connection c, String email) throws Exception {
        try (PreparedStatement ps = c.prepareStatement("SELECT expires_at FROM password_resets WHERE email=?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;
                long issued = rs.getTimestamp(1).getTime() - TTL_MS;
                return System.currentTimeMillis() - issued < RESEND_GAP_MS;
            }
        }
    }

    private void reset(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        String email = session == null ? null : (String) session.getAttribute("resetEmail");
        String otp = req.getParameter("otp") == null ? "" : req.getParameter("otp").trim();
        String pass = req.getParameter("newPassword");
        if (email == null) {
            resp.sendRedirect("forgot.jsp?error=start_again");
            return;
        }
        if (pass == null || pass.length() < 6) {
            resp.sendRedirect("reset.jsp?error=short_password");
            return;
        }
        try (Connection c = DatabaseConnection.getConnection()) {
            String hash = null;
            Timestamp expires = null;
            int attempts = 0;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT otp_hash, expires_at, attempts FROM password_resets WHERE email=?")) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) { hash = rs.getString(1); expires = rs.getTimestamp(2); attempts = rs.getInt(3); }
                }
            }
            if (hash == null || expires.getTime() < System.currentTimeMillis() || attempts >= MAX_ATTEMPTS) {
                resp.sendRedirect("forgot.jsp?error=code_expired");
                return;
            }
            if (!BCrypt.checkpw(otp, hash)) {
                try (PreparedStatement ps = c.prepareStatement("UPDATE password_resets SET attempts = attempts + 1 WHERE email=?")) {
                    ps.setString(1, email);
                    ps.executeUpdate();
                }
                resp.sendRedirect("reset.jsp?error=wrong_code");
                return;
            }
            try (PreparedStatement ps = c.prepareStatement("UPDATE users SET password=? WHERE LOWER(email)=?")) {
                ps.setString(1, BCrypt.hashpw(pass, BCrypt.gensalt(10)));
                ps.setString(2, email);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM password_resets WHERE email=?")) {
                ps.setString(1, email);
                ps.executeUpdate();
            }
            session.removeAttribute("resetEmail");
            resp.sendRedirect("login.jsp?message=password_reset");
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect("reset.jsp?error=server");
        }
    }
}
