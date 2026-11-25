package com.easyroute.chapathidelivery.user.tool;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** Local-only helper, launched by scripts/reset-admin-password.ps1. */
public final class AdminPasswordResetTool {
    private AdminPasswordResetTool() { }

    public static void main(String[] args) throws SQLException {
        String email = required("RESET_ADMIN_EMAIL");
        String password = required("RESET_ADMIN_PASSWORD");
        if (password.length() < 12) {
            throw new IllegalArgumentException("The new administrator password must be at least 12 characters.");
        }

        String jdbcUrl = System.getenv().getOrDefault(
                "DB_URL", "jdbc:postgresql://localhost:5433/chapathi_orders");
        String username = System.getenv().getOrDefault("DB_USERNAME", "chapathi_app");
        String databasePassword = required("DB_PASSWORD");
        String hash = new BCryptPasswordEncoder(12).encode(password);

        try (Connection connection = DriverManager.getConnection(jdbcUrl, username, databasePassword)) {
            connection.setAutoCommit(false);
            try (PreparedStatement findAdmin = connection.prepareStatement(
                    "SELECT id FROM users WHERE lower(email) = lower(?) AND role = 'ADMIN' AND account_status = 'ACTIVE'")) {
                findAdmin.setString(1, email);
                try (ResultSet result = findAdmin.executeQuery()) {
                    if (!result.next()) {
                        connection.rollback();
                        throw new IllegalArgumentException("No active administrator account exists for that email.");
                    }
                }
            }
            try (PreparedStatement update = connection.prepareStatement(
                    "UPDATE users SET password_hash = ?, updated_at = now() WHERE lower(email) = lower(?) AND role = 'ADMIN' AND account_status = 'ACTIVE'")) {
                update.setString(1, hash);
                update.setString(2, email);
                if (update.executeUpdate() != 1) {
                    connection.rollback();
                    throw new IllegalStateException("Expected to update exactly one active admin account.");
                }
            }
            connection.commit();
            System.out.println("Administrator password reset successfully. You can now sign in with the new password.");
        }
    }

    private static String required(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Required environment value is missing: " + name);
        }
        return value;
    }
}
