package com.example.studentdbms;

import java.sql.SQLException;

public class App {
    public static void main(String[] args) {
        try {
            DatabaseInitializer.createStudentsTableIfMissing();
            new ConsoleMenu(new StudentDao()).start();
        } catch (SQLException exception) {
            System.err.println("Database error: " + exception.getMessage());
            System.err.println("Check MySQL is running and DB_URL, DB_USER, DB_PASSWORD are correct.");
        }
    }
}
