package daos;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 * Reads connection details from environment variables so no credentials live in the repo.
 *   DB_URL  e.g. jdbc:mysql://host:3306/task_management_db
 *   DB_USER
 *   DB_PASS
 */
public class DatabaseConnection {
    private static String env(String key, String fallback) {
        String v = System.getenv(key);
        return (v == null || v.isEmpty()) ? fallback : v;
    }

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(
                    env("DB_URL", "jdbc:mysql://localhost:3306/task_management_db"),
                    env("DB_USER", "root"),
                    env("DB_PASS", ""));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
