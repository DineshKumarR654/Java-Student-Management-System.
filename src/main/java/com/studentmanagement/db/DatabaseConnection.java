package com.studentmanagement.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Creates JDBC connections using environment-based configuration. */
public final class DatabaseConnection {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/student_management?serverTimezone=UTC";

    private DatabaseConnection() { }

    public static Connection getConnection() throws SQLException {
        String url = environmentValue("DB_URL", DEFAULT_URL);
        String user = environmentValue("DB_USER", null);
        String password = environmentValue("DB_PASSWORD", null);
        if (user == null || password == null) {
            throw new SQLException("Database credentials are not configured. Set DB_USER and DB_PASSWORD environment variables.");
        }
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException exception) {
            throw new SQLException("Could not connect to MySQL. Check that MySQL is running and DB_URL, DB_USER, and DB_PASSWORD are correct.", exception);
        }
    }

    private static String environmentValue(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}
