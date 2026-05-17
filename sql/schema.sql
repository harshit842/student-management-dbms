CREATE DATABASE IF NOT EXISTS student_management_db;

USE student_management_db;

CREATE TABLE IF NOT EXISTS students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    department VARCHAR(80) NOT NULL,
    enrollment_year INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO students (name, email, phone, department, enrollment_year)
VALUES
    ('Aarav Sharma', 'aarav.sharma@example.com', '9876543210', 'Computer Science', 2024),
    ('Priya Verma', 'priya.verma@example.com', '9123456780', 'Information Technology', 2023)
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    phone = VALUES(phone),
    department = VALUES(department),
    enrollment_year = VALUES(enrollment_year);
