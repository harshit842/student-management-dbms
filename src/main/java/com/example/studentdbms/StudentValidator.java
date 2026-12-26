package com.example.studentdbms;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public final class StudentValidator {
    public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_EMAIL_LENGTH = 120;
    public static final int MAX_PHONE_LENGTH = 20;
    public static final int MAX_DEPARTMENT_LENGTH = 80;
    public static final int MIN_ENROLLMENT_YEAR = 1950;

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_ALLOWED_PATTERN =
            Pattern.compile("^[0-9+\\-()\\s]+$");

    private StudentValidator() {
    }

    public static int maxEnrollmentYear() {
        return Year.now().getValue() + 1;
    }

    public static Student normalize(Student student) {
        return new Student(
                student.id(),
                clean(student.name()),
                clean(student.email()).toLowerCase(Locale.ROOT),
                clean(student.phone()),
                clean(student.department()),
                student.enrollmentYear()
        );
    }

    public static List<String> validate(Student student) {
        List<String> errors = new ArrayList<>();
        addIfPresent(errors, validateName(student.name()));
        addIfPresent(errors, validateEmail(student.email()));
        addIfPresent(errors, validatePhone(student.phone()));
        addIfPresent(errors, validateDepartment(student.department()));
        addIfPresent(errors, validateEnrollmentYear(student.enrollmentYear()));
        return errors;
    }

    public static String validateName(String name) {
        String value = clean(name);
        if (value.isEmpty()) {
            return "Name is required.";
        }
        if (value.length() > MAX_NAME_LENGTH) {
            return "Name must be at most " + MAX_NAME_LENGTH + " characters.";
        }
        return null;
    }

    public static String validateEmail(String email) {
        String value = clean(email);
        if (value.isEmpty()) {
            return "Email is required.";
        }
        if (value.length() > MAX_EMAIL_LENGTH) {
            return "Email must be at most " + MAX_EMAIL_LENGTH + " characters.";
        }
        if (!EMAIL_PATTERN.matcher(value).matches()) {
            return "Enter a valid email address.";
        }
        return null;
    }

    public static String validatePhone(String phone) {
        String value = clean(phone);
        if (value.isEmpty()) {
            return "Phone number is required.";
        }
        if (value.length() > MAX_PHONE_LENGTH) {
            return "Phone number must be at most " + MAX_PHONE_LENGTH + " characters.";
        }
        if (!PHONE_ALLOWED_PATTERN.matcher(value).matches()) {
            return "Phone number can only contain digits, spaces, +, -, and parentheses.";
        }
        long digitCount = value.chars().filter(Character::isDigit).count();
        if (digitCount < 7 || digitCount > 15) {
            return "Phone number must contain between 7 and 15 digits.";
        }
        return null;
    }

    public static String validateDepartment(String department) {
        String value = clean(department);
        if (value.isEmpty()) {
            return "Department is required.";
        }
        if (value.length() > MAX_DEPARTMENT_LENGTH) {
            return "Department must be at most " + MAX_DEPARTMENT_LENGTH + " characters.";
        }
        return null;
    }

    public static String validateEnrollmentYear(int enrollmentYear) {
        int maxYear = maxEnrollmentYear();
        if (enrollmentYear < MIN_ENROLLMENT_YEAR || enrollmentYear > maxYear) {
            return "Enrollment year must be between " + MIN_ENROLLMENT_YEAR + " and " + maxYear + ".";
        }
        return null;
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private static void addIfPresent(List<String> errors, String error) {
        if (error != null) {
            errors.add(error);
        }
    }
}
