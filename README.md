# Student Management DBMS Project

A complete Java + DBMS console project for managing student records. It uses embedded H2, so it runs without installing a separate database server.

## Features

- Add a student
- View all students
- Search students by name, email, department, or phone
- Update student details
- Delete a student
- Automatically creates the `students` table if it does not exist
- Uses JDBC prepared statements for database operations

## Requirements

- Java 17 or newer
- Maven, or IntelliJ IDEA with Maven support

## Run With Embedded H2

From this project folder:

```powershell
mvn compile exec:java
```

The app creates its database files in the `data` folder automatically.

The app reads database settings from environment variables. If not set, it uses these defaults:

- `DB_URL=jdbc:h2:file:./data/student_management;MODE=MySQL;DATABASE_TO_UPPER=false`
- `DB_USER=sa`
- `DB_PASSWORD=`


In IntelliJ IDEA:

1. Open the `student-management-dbms` folder.
2. Let IntelliJ load the Maven project.
3. Update the environment variables in the run configuration if needed.
4. Run `com.example.studentdbms.App`.

## Project Structure

```text
student-management-dbms
├── pom.xml
├── README.md
├── sql
│   └── schema.sql
└── src
    └── main
        └── java
            └── com
                └── example
                    └── studentdbms
                        ├── App.java
                        ├── ConsoleMenu.java
                        ├── DatabaseConfig.java
                        ├── DatabaseInitializer.java
                        ├── Student.java
                        └── StudentDao.java
```
