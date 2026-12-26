# Student Management DBMS Project

A Java 17 + JDBC student management project supporting both a **Console App** and a built-in **Web App** (no external web framework required). It uses embedded H2 by default so it runs without installing a separate database server, and also supports MySQL via environment variables.

## Features

- Add, view, update, and delete students (CRUD)
- Case-insensitive search across name, email, phone, and department
- Shared input validation (email format, phone digit count, field lengths, enrollment year range)
- Friendly duplicate-email handling for both H2 and MySQL
- Department-wise student summary (`GROUP BY department`)
- Export students to CSV (file export from console menu, download endpoint from web app)
- Press Enter during console update to keep existing field values
- Delete confirmation in both console and web interfaces
- Automatic table creation (and MySQL database creation when `DB_URL` points to MySQL)
- JDBC prepared statements for database operations

## Requirements

- Java 17 or newer
- Maven (or IntelliJ IDEA with Maven support)
- Optional: MySQL 8+ (only if switching away from embedded H2)

## Configuration

The app reads database and server settings from environment variables. If not set, it uses these defaults:

| Variable | Default | Description |
| --- | --- | --- |
| `DB_URL` | `jdbc:h2:file:./data/student_management;MODE=MySQL;DATABASE_TO_UPPER=false` | JDBC connection URL (H2 or MySQL) |
| `DB_USER` | `sa` | Database username |
| `DB_PASSWORD` | *(empty)* | Database password |
| `PORT` | `8080` | Port for the built-in web app |

## Run With Embedded H2

### Console App

```powershell
mvn compile exec:java
```

Or on Windows:

```powershell
.\run.bat
```

The app creates its database files in the `data` folder automatically.

### Web App

```powershell
mvn compile exec:java -Dexec.mainClass="com.example.studentdbms.WebApp"
```

Then open `http://localhost:8080`.

Available web endpoints:

- `GET /` — Student list, department summary, search (`?search=`), and edit form (`?edit=<id>`)
- `POST /students/create` — Validate and create a student
- `POST /students/update` — Validate and update a student
- `POST /students/delete` — Delete a student
- `GET /students/export` — Download students as CSV (supports `?search=`)

## Run With MySQL

1. Create the schema (or let `DatabaseInitializer` create it automatically) using `sql/schema.sql`.
2. Set `DB_URL`, `DB_USER`, and `DB_PASSWORD` in your environment (avoid hardcoding credentials in scripts).
3. Run `.\start-mysql-app.bat` for the console app or `.\start-web.bat` for the web app. Both scripts prompt for `DB_PASSWORD` if it is not already set.

## Project Structure

```text
student-management-dbms
├── pom.xml
├── README.md
├── run.bat
├── run-mysql.bat
├── start-mysql-app.bat
├── start-web.bat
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
                        ├── CsvExporter.java
                        ├── DatabaseConfig.java
                        ├── DatabaseInitializer.java
                        ├── Student.java
                        ├── StudentDao.java
                        ├── StudentValidator.java
                        └── WebApp.java
```
