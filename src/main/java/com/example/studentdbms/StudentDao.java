package com.example.studentdbms;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StudentDao {
    public int create(Student student) throws SQLException {
        Student normalized = StudentValidator.normalize(student);
        String sql = """
                INSERT INTO students (name, email, phone, department, enrollment_year)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fillStudentFields(statement, normalized);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException("Creating student failed; no generated ID returned.");
    }

    public List<Student> findAll() throws SQLException {
        String sql = """
                SELECT id, name, email, phone, department, enrollment_year
                FROM students
                ORDER BY id
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return mapStudents(resultSet);
        }
    }

    public Student findById(int id) throws SQLException {
        String sql = """
                SELECT id, name, email, phone, department, enrollment_year
                FROM students
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapStudent(resultSet);
                }
            }
        }

        return null;
    }

    public List<Student> search(String keyword) throws SQLException {
        String sql = """
                SELECT id, name, email, phone, department, enrollment_year
                FROM students
                WHERE LOWER(name) LIKE ?
                   OR LOWER(email) LIKE ?
                   OR LOWER(phone) LIKE ?
                   OR LOWER(department) LIKE ?
                ORDER BY id
                """;

        String normalizedKeyword = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        String searchPattern = "%" + normalizedKeyword + "%";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, searchPattern);
            statement.setString(2, searchPattern);
            statement.setString(3, searchPattern);
            statement.setString(4, searchPattern);

            try (ResultSet resultSet = statement.executeQuery()) {
                return mapStudents(resultSet);
            }
        }
    }

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM students";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? resultSet.getInt(1) : 0;
        }
    }

    public Map<String, Integer> countByDepartment() throws SQLException {
        String sql = """
                SELECT department, COUNT(*) AS student_count
                FROM students
                GROUP BY department
                ORDER BY student_count DESC, department ASC
                """;

        Map<String, Integer> counts = new LinkedHashMap<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                counts.put(resultSet.getString("department"), resultSet.getInt("student_count"));
            }
        }
        return counts;
    }

    public boolean update(Student student) throws SQLException {
        Student normalized = StudentValidator.normalize(student);
        String sql = """
                UPDATE students
                SET name = ?, email = ?, phone = ?, department = ?, enrollment_year = ?
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            fillStudentFields(statement, normalized);
            statement.setInt(6, normalized.id());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM students WHERE id = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    public static boolean isDuplicateEmailError(SQLException exception) {
        SQLException current = exception;
        while (current != null) {
            String sqlState = current.getSQLState();
            if ("23000".equals(sqlState) || "23505".equals(sqlState) || current.getErrorCode() == 1062) {
                return true;
            }
            current = current.getNextException();
        }
        return false;
    }

    private void fillStudentFields(PreparedStatement statement, Student student) throws SQLException {
        statement.setString(1, student.name());
        statement.setString(2, student.email());
        statement.setString(3, student.phone());
        statement.setString(4, student.department());
        statement.setInt(5, student.enrollmentYear());
    }

    private List<Student> mapStudents(ResultSet resultSet) throws SQLException {
        List<Student> students = new ArrayList<>();
        while (resultSet.next()) {
            students.add(mapStudent(resultSet));
        }
        return students;
    }

    private Student mapStudent(ResultSet resultSet) throws SQLException {
        return new Student(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                resultSet.getString("email"),
                resultSet.getString("phone"),
                resultSet.getString("department"),
                resultSet.getInt("enrollment_year")
        );
    }
}
