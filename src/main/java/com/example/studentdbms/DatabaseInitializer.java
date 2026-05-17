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

        String serverUrl = url.substring(0, url.indexOf(databaseName));
        try (Connection connection = java.sql.DriverManager.getConnection(
                serverUrl,
                DatabaseConfig.getUser(),
                DatabaseConfig.getPassword());
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE DATABASE IF NOT EXISTS `" + databaseName + "`");
        }
    }

    private static String extractMySqlDatabaseName(String url) {
        int lastSlash = url.lastIndexOf('/');
        if (lastSlash < 0 || lastSlash == url.length() - 1) {
            return "";
        }

        String databaseAndOptions = url.substring(lastSlash + 1);
        int optionStart = databaseAndOptions.indexOf('?');
        if (optionStart >= 0) {
            return databaseAndOptions.substring(0, optionStart);
        }
        return databaseAndOptions;
    }
}
