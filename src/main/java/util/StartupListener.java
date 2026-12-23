package util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

import daos.DatabaseConnection;
import org.mindrot.jbcrypt.BCrypt;

/**
 * On startup: create the tables if they do not exist, and create the first admin
 * from ADMIN_USER / ADMIN_PASSWORD (only when no admin exists yet).
 */
@WebListener
public class StartupListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        // The database may still be waking up (free tiers sleep), so retry for about a minute.
        for (int attempt = 1; attempt <= 12; attempt++) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                if (conn != null) {
                    runSchema(conn);
                    seedAdmin(conn);
                    return;
                }
            } catch (Exception e) {
                System.err.println("[ManageX] Schema setup attempt " + attempt + " failed: " + e.getMessage());
            }
            try { Thread.sleep(5000); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); return; }
        }
        System.err.println("[ManageX] Gave up setting up the database after 12 attempts.");
    }

    private void runSchema(Connection conn) throws Exception {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("schema.sql");
             BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = r.readLine()) != null) sb.append(line).append('\n');
            for (String stmt : sb.toString().split(";")) {
                if (stmt.trim().isEmpty()) continue;
                try (Statement st = conn.createStatement()) {
                    st.execute(stmt);
                }
            }
            // Older databases only knew three roles; add 'judge' (safe to repeat).
            try (Statement st = conn.createStatement()) {
                st.execute("ALTER TABLE users MODIFY role ENUM('admin','team_leader','team_member','judge') NOT NULL DEFAULT 'team_member'");
            }
        }
    }

    private void seedAdmin(Connection conn) throws Exception {
        String pass = System.getenv("ADMIN_PASSWORD");
        if (pass == null || pass.length() < 8) {
            System.out.println("[ManageX] ADMIN_PASSWORD not set (min 8 chars); no admin seeded.");
            return;
        }
        String user = System.getenv("ADMIN_USER");
        if (user == null || user.isEmpty()) user = "admin";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users WHERE role='admin'")) {
            rs.next();
            if (rs.getInt(1) > 0) return;
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users (username, password, full_name, role, email) VALUES (?, ?, ?, 'admin', ?)")) {
            ps.setString(1, user);
            ps.setString(2, BCrypt.hashpw(pass, BCrypt.gensalt(10)));
            ps.setString(3, "System Administrator");
            ps.setString(4, user + "@managex.local");
            ps.executeUpdate();
            System.out.println("[ManageX] Admin '" + user + "' created.");
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) { DatabaseConnection.shutdown(); }
}
