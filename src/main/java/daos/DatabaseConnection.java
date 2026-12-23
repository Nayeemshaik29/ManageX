package daos;

import java.sql.Connection;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

/**
 * Hands out pooled connections so a page does not pay for a new secure connection to the
 * database on every query. Settings come from environment variables:
 *   DB_URL  e.g. jdbc:mysql://host:3306/task_management_db
 *   DB_USER
 *   DB_PASS
 * Callers keep using try-with-resources; closing a connection returns it to the pool.
 */
public class DatabaseConnection {
    private static HikariDataSource pool;

    private static String env(String key, String fallback) {
        String v = System.getenv(key);
        return (v == null || v.isEmpty()) ? fallback : v;
    }

    private static synchronized HikariDataSource pool() {
        if (pool == null || pool.isClosed()) {
            HikariConfig c = new HikariConfig();
            c.setJdbcUrl(env("DB_URL", "jdbc:mysql://localhost:3306/task_management_db"));
            c.setUsername(env("DB_USER", "root"));
            c.setPassword(env("DB_PASS", ""));
            c.setDriverClassName("com.mysql.cj.jdbc.Driver");
            c.setMaximumPoolSize(4);          // small: the free plan has 512 MB of memory
            c.setMinimumIdle(1);
            c.setConnectionTimeout(15000);
            c.setIdleTimeout(300000);
            c.setMaxLifetime(1200000);        // renew before the database closes old connections
            c.setKeepaliveTime(240000);
            c.addDataSourceProperty("cachePrepStmts", "true");
            c.addDataSourceProperty("prepStmtCacheSize", "50");
            pool = new HikariDataSource(c);   // throws if the database is unreachable; retried next call
        }
        return pool;
    }

    public static Connection getConnection() {
        try {
            return pool().getConnection();
        } catch (Exception e) {
            System.err.println("[ManageX] Database connection failed: " + e.getMessage());
            return null;
        }
    }

    public static synchronized void shutdown() {
        if (pool != null) pool.close();
    }
}
