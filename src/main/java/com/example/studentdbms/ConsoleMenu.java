package com.example.studentdbms;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Function;

public class ConsoleMenu {
    private static final String DEFAULT_EXPORT_PATH = "exports/students.csv";

    private final StudentDao studentDao;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleMenu(StudentDao studentDao) {
        this.studentDao = studentDao;
    }

    public void start() throws SQLException {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ", null);

            switch (choice) {
                case 1 -> addStudent();
                case 2 -> showAllStudents();
                case 3 -> searchStudents();
                case 4 -> updateStudent();
                case 5 -> deleteStudent();
                case 6 -> showDepartmentSummary();
                case 7 -> exportStudentsToCsv();
                case 0 -> running = false;
                default -> System.out.println("Invalid option.");
            }
        }

        System.out.println("Goodbye.");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("===== Student Management System =====");
        System.out.println("1. Add student");
        System.out.println("2. View all students");
        System.out.println("3. Search students");
        System.out.println("4. Update student");
        System.out.println("5. Delete student");
        System.out.println("6. Department summary");
        System.out.println("7. Export students to CSV");
        System.out.println("0. Exit");
    }

    private void addStudent() throws SQLException {
        Student student = readStudentDetails(null);
        try {
            int id = studentDao.create(student);
            System.out.println("Student added with ID: " + id);
        } catch (SQLException exception) {
            if (StudentDao.isDuplicateEmailError(exception)) {
                System.out.println("A student with that email already exists.");
            } else {
                throw exception;
            }
        }
    }

    private void showAllStudents() throws SQLException {
        List<Student> students = studentDao.findAll();
        printStudents(students);
        if (!students.isEmpty()) {
            System.out.println("Total students: " + students.size());
        }
    }

    private void searchStudents() throws SQLException {
        String keyword = readRequiredText("Enter search keyword: ");
        printStudents(studentDao.search(keyword));
    }

    private void updateStudent() throws SQLException {
        int id = readInt("Enter student ID to update: ", null);
        Student existingStudent = studentDao.findById(id);

        if (existingStudent == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.println("Current details:");
        printStudents(List.of(existingStudent));
        System.out.println("Press Enter to keep the current value.");

        Student updatedStudent = readStudentDetails(existingStudent);
        try {
            if (studentDao.update(updatedStudent)) {
                System.out.println("Student updated.");
            } else {
                System.out.println("Update failed.");
            }
        } catch (SQLException exception) {
            if (StudentDao.isDuplicateEmailError(exception)) {
                System.out.println("A student with that email already exists.");
            } else {
                throw exception;
            }
        }
    }

    private void deleteStudent() throws SQLException {
        int id = readInt("Enter student ID to delete: ", null);
        Student existingStudent = studentDao.findById(id);
        if (existingStudent == null) {
            System.out.println("Student not found.");
            return;
        }

        printStudents(List.of(existingStudent));
        System.out.print("Confirm delete (y/N): ");
        if (!scanner.hasNextLine() || !scanner.nextLine().trim().equalsIgnoreCase("y")) {
            System.out.println("Delete cancelled.");
            return;
        }

        if (studentDao.delete(id)) {
            System.out.println("Student deleted.");
        } else {
            System.out.println("Student not found.");
        }
    }

    private void showDepartmentSummary() throws SQLException {
        Map<String, Integer> summary = studentDao.countByDepartment();
        if (summary.isEmpty()) {
            System.out.println("No students found.");
            return;
        }

        int total = 0;
        System.out.printf("%-28s %s%n", "Department", "Students");
        System.out.println("-------------------------------------");
        for (Map.Entry<String, Integer> entry : summary.entrySet()) {
            System.out.printf("%-28s %d%n", entry.getKey(), entry.getValue());
            total += entry.getValue();
        }
        System.out.println("-------------------------------------");
        System.out.printf("%-28s %d%n", "Total", total);
    }

    private void exportStudentsToCsv() throws SQLException {
        List<Student> students = studentDao.findAll();
        if (students.isEmpty()) {
            System.out.println("No students to export.");
            return;
        }

        System.out.print("Output file [" + DEFAULT_EXPORT_PATH + "]: ");
        String input = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        Path outputPath = Path.of(input.isEmpty() ? DEFAULT_EXPORT_PATH : input);

        try {
            CsvExporter.exportToFile(students, outputPath);
            System.out.println("Exported " + students.size() + " students to " + outputPath);
        } catch (IOException exception) {
            System.out.println("Export failed: " + exception.getMessage());
        }
    }

    private Student readStudentDetails(Student existing) {
        int id = existing == null ? 0 : existing.id();
        String name = readValidatedText("Name", existing == null ? null : existing.name(), StudentValidator::validateName);
        String email = readValidatedText("Email", existing == null ? null : existing.email(), StudentValidator::validateEmail);
        String phone = readValidatedText("Phone", existing == null ? null : existing.phone(), StudentValidator::validatePhone);
        String department = readValidatedText("Department", existing == null ? null : existing.department(), StudentValidator::validateDepartment);
        int enrollmentYear = readValidatedYear(existing == null ? null : existing.enrollmentYear());
        return StudentValidator.normalize(new Student(id, name, email, phone, department, enrollmentYear));
    }

    private void printStudents(List<Student> students) {
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }

        System.out.printf("%-5s %-22s %-30s %-16s %-24s %-6s%n",
                "ID", "Name", "Email", "Phone", "Department", "Year");
        System.out.println("------------------------------------------------------------------------------------------------------------");
        for (Student student : students) {
            System.out.printf("%-5d %-22s %-30s %-16s %-24s %-6d%n",
                    student.id(),
                    student.name(),
                    student.email(),
                    student.phone(),
                    student.department(),
                    student.enrollmentYear());
        }
    }

    private String readRequiredText(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return "";
            }
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Value is required.");
        }
    }

    private String readValidatedText(String label, String defaultValue, Function<String, String> validator) {
        while (true) {
            System.out.print(defaultValue == null ? label + ": " : label + " [" + defaultValue + "]: ");
            if (!scanner.hasNextLine()) {
                return defaultValue == null ? "" : defaultValue;
            }
            String input = scanner.nextLine().trim();
            String value = (input.isEmpty() && defaultValue != null) ? defaultValue : input;
            String error = validator.apply(value);
            if (error == null) {
                return value;
            }
            System.out.println(error);
        }
    }

    private int readValidatedYear(Integer defaultValue) {
        while (true) {
            String prompt = defaultValue == null
                    ? "Enrollment year: "
                    : "Enrollment year [" + defaultValue + "]: ";
            int year = readInt(prompt, defaultValue);
            String error = StudentValidator.validateEnrollmentYear(year);
            if (error == null) {
                return year;
            }
            System.out.println(error);
        }
    }

    private int readInt(String prompt, Integer defaultValue) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return defaultValue == null ? 0 : defaultValue;
            }
            String value = scanner.nextLine().trim();
            if (value.isEmpty() && defaultValue != null) {
                return defaultValue;
            }
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException exception) {
                System.out.println("Enter a valid number.");
            }
        }
    }
}
