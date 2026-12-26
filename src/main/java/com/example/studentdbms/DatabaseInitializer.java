package com.example.studentdbms;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInitializer {
    private DatabaseInitializer() {
    }

    public static void createStudentsTableIfMissing() throws SQLException {
        createDatabaseIfUsingMySql();

        String sql = """
                CREATE TABLE IF NOT EXISTS students (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(100) NOT NULL,
                    email VARCHAR(120) NOT NULL UNIQUE,
                    phone VARCHAR(20) NOT NULL,
                    department VARCHAR(80) NOT NULL,
                    enrollment_year INT NOT NULL,
                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                )
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    private static void createDatabaseIfUsingMySql() throws SQLException {
        String url = DatabaseConfig.getUrl();
        if (!url.startsWith("jdbc:mysql://")) {
            return;
        }

        String databaseName = extractMySqlDatabaseName(url);
        if (databaseName.isBlank()) {
            return;
        }
        if (!databaseName.matches("[A-Za-z0-9_]+")) {
            throw new SQLException("Invalid MySQL database name in DB_URL: " + databaseName);
        }

        int optionStart = url.indexOf('?');
        String urlWithoutOptions = optionStart >= 0 ? url.substring(0, optionStart) : url;
        String options = optionStart >= 0 ? url.substring(optionStart) : "";
        int lastSlash = urlWithoutOptions.lastIndexOf('/');
        String serverUrl = urlWithoutOptions.substring(0, lastSlash + 1) + options;
        try (Connection connection = java.sql.DriverManager.getConnection(
                serverUrl,
                DatabaseConfig.getUser(),
                DatabaseConfig.getPassword());
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE DATABASE IF NOT EXISTS `" + databaseName + "`");
        }
    }

    static String extractMySqlDatabaseName(String url) {
        int optionStart = url.indexOf('?');
        String urlWithoutOptions = optionStart >= 0 ? url.substring(0, optionStart) : url;
        int lastSlash = urlWithoutOptions.lastIndexOf('/');
        if (lastSlash < 0 || lastSlash == urlWithoutOptions.length() - 1) {
            return "";
        }
        // Ignore the "://" in "jdbc:mysql://"
        if (lastSlash > 0 && urlWithoutOptions.charAt(lastSlash - 1) == '/') {
            return "";
        }
        return urlWithoutOptions.substring(lastSlash + 1).trim();
    }
}
