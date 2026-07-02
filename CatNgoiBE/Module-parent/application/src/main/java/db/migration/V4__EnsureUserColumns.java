package db.migration;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Safety-net migration: adds full_name and phone_number to users if they are
 * missing.  Runs after V2/V3 regardless of their success or failed state
 * (Flyway is configured with ignore-migration-patterns: *:failed).
 *
 * Uses INFORMATION_SCHEMA so it works on both MySQL 5.7 and 8.0 without
 * relying on the "IF NOT EXISTS" ALTER TABLE syntax (MySQL 8.0.3+).
 */
public class V4__EnsureUserColumns extends BaseJavaMigration {

    @Override
    public void migrate(Context context) throws Exception {
        Connection conn = context.getConnection();

        if (!columnExists(conn, "full_name")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(
                    "ALTER TABLE users ADD COLUMN full_name VARCHAR(100) NULL AFTER email"
                );
            }
        }

        if (!columnExists(conn, "phone_number")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(
                    "ALTER TABLE users ADD COLUMN phone_number VARCHAR(20) NULL AFTER full_name"
                );
            }
        }
    }

    private boolean columnExists(Connection conn, String columnName) throws Exception {
        String sql =
            "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS " +
            "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' AND COLUMN_NAME = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, columnName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
}
