package com.example.studentdbms;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {
    private final StudentDao studentDao;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleMenu(StudentDao studentDao) {
        this.studentDao = studentDao;
    }

    public void start() throws SQLException {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ");

            switch (choice) {
                case 1 -> addStudent();
                case 2 -> showAllStudents();
                case 3 -> searchStudents();
                case 4 -> updateStudent();
                case 5 -> deleteStudent();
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
        System.out.println("0. Exit");
    }

    private void addStudent() throws SQLException {
        Student student = readStudentDetails(0);
        int id = studentDao.create(student);
        System.out.println("Student added with ID: " + id);
    }

    private void showAllStudents() throws SQLException {
        printStudents(studentDao.findAll());
    }

    private void searchStudents() throws SQLException {
        String keyword = readText("Enter search keyword: ");
        printStudents(studentDao.search(keyword));
    }

    private void updateStudent() throws SQLException {
        int id = readInt("Enter student ID to update: ");
        Student existingStudent = studentDao.findById(id);

        if (existingStudent == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.println("Current details:");
        printStudents(List.of(existingStudent));

        Student updatedStudent = readStudentDetails(id);
        if (studentDao.update(updatedStudent)) {
            System.out.println("Student updated.");
        } else {
            System.out.println("Update failed.");
        }
    }

    private void deleteStudent() throws SQLException {
        int id = readInt("Enter student ID to delete: ");
        if (studentDao.delete(id)) {
            System.out.println("Student deleted.");
        } else {
            System.out.println("Student not found.");
        }
    }

    private Student readStudentDetails(int id) {
        String name = readText("Name: ");
        String email = readText("Email: ");
        String phone = readText("Phone: ");
        String department = readText("Department: ");
        int enrollmentYear = readInt("Enrollment year: ");
        return new Student(id, name, email, phone, department, enrollmentYear);
    }

    private void printStudents(List<Student> students) {
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }

        System.out.printf("%-5s %-22s %-30s %-15s %-24s %-6s%n",
                "ID", "Name", "Email", "Phone", "Department", "Year");
        System.out.println("------------------------------------------------------------------------------------------------------------");
        for (Student student : students) {
            System.out.printf("%-5d %-22s %-30s %-15s %-24s %-6d%n",
                    student.id(),
                    student.name(),
                    student.email(),
                    student.phone(),
                    student.department(),
                    student.enrollmentYear());
        }
    }

    private String readText(String prompt) {
        String value;
        do {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return "";
            }
            value = scanner.nextLine().trim();
            if (value.isEmpty()) {
                System.out.println("Value is required.");
            }
        } while (value.isEmpty());
        return value;
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return 0;
            }
            String value = scanner.nextLine().trim();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException exception) {
                System.out.println("Enter a valid number.");
            }
        }
    }
}
