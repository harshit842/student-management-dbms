package com.example.studentdbms;

public record Student(
        int id,
        String name,
        String email,
        String phone,
        String department,
        int enrollmentYear
) {
}
