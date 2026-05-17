package com.example.studentdbms;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WebApp {
    private static final int PORT = 8080;
    private final StudentDao studentDao = new StudentDao();

    public static void main(String[] args) throws IOException, SQLException {
        DatabaseInitializer.createStudentsTableIfMissing();
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        WebApp app = new WebApp();

        server.createContext("/", app::home);
        server.createContext("/students/create", app::createStudent);
        server.createContext("/students/update", app::updateStudent);
        server.createContext("/students/delete", app::deleteStudent);
        server.setExecutor(null);
        server.start();

        System.out.println("Student Management DBMS is running.");
        System.out.println("Open: http://localhost:" + PORT);
    }

    private void home(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            send(exchange, 405, "Method not allowed", "text/plain");
            return;
        }

        try {
            Map<String, String> query = parseQuery(exchange.getRequestURI().getRawQuery());
            String search = query.getOrDefault("search", "");
            Student editStudent = null;
            if (query.containsKey("edit")) {
                editStudent = studentDao.findById(parseInt(query.get("edit"), 0));
            }

            List<Student> students = search.isBlank() ? studentDao.findAll() : studentDao.search(search);
            send(exchange, 200, page(students, search, editStudent), "text/html; charset=UTF-8");
        } catch (SQLException exception) {
            send(exchange, 500, errorPage(exception), "text/html; charset=UTF-8");
        }
    }

    private void createStudent(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            redirect(exchange, "/");
            return;
        }

        try {
            Map<String, String> form = readForm(exchange);
            studentDao.create(studentFromForm(0, form));
            redirect(exchange, "/");
        } catch (SQLException exception) {
            send(exchange, 500, errorPage(exception), "text/html; charset=UTF-8");
        }
    }

    private void updateStudent(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            redirect(exchange, "/");
            return;
        }

        try {
            Map<String, String> form = readForm(exchange);
            int id = parseInt(form.get("id"), 0);
            studentDao.update(studentFromForm(id, form));
            redirect(exchange, "/");
        } catch (SQLException exception) {
            send(exchange, 500, errorPage(exception), "text/html; charset=UTF-8");
        }
    }

    private void deleteStudent(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            redirect(exchange, "/");
            return;
        }

        try {
            Map<String, String> form = readForm(exchange);
            studentDao.delete(parseInt(form.get("id"), 0));
            redirect(exchange, "/");
        } catch (SQLException exception) {
            send(exchange, 500, errorPage(exception), "text/html; charset=UTF-8");
        }
    }

    private Student studentFromForm(int id, Map<String, String> form) {
        return new Student(
                id,
                form.getOrDefault("name", ""),
                form.getOrDefault("email", ""),
                form.getOrDefault("phone", ""),
                form.getOrDefault("department", ""),
                parseInt(form.get("enrollmentYear"), 0)
        );
    }

    private String page(List<Student> students, String search, Student editStudent) {
        String action = editStudent == null ? "/students/create" : "/students/update";
        String submitText = editStudent == null ? "Add Student" : "Update Student";

        return """
                <!doctype html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Student Management DBMS</title>
                    <style>
                        * { box-sizing: border-box; }
                        body { margin: 0; font-family: Arial, sans-serif; background: #f6f7f9; color: #1f2933; }
                        header { background: #263238; color: white; padding: 18px 28px; }
                        main { max-width: 1100px; margin: 24px auto; padding: 0 18px; display: grid; gap: 18px; }
                        section { background: white; border: 1px solid #d9dee5; border-radius: 8px; padding: 18px; }
                        h1 { margin: 0; font-size: 24px; }
                        h2 { margin: 0 0 14px; font-size: 18px; }
                        form.grid { display: grid; grid-template-columns: repeat(3, minmax(160px, 1fr)); gap: 12px; align-items: end; }
                        label { display: grid; gap: 6px; font-size: 13px; font-weight: 700; color: #40515f; }
                        input { height: 38px; border: 1px solid #bac3cc; border-radius: 6px; padding: 8px 10px; font-size: 14px; }
                        button, .button { height: 38px; border: 0; border-radius: 6px; padding: 0 14px; background: #006d77; color: white; cursor: pointer; text-decoration: none; display: inline-flex; align-items: center; justify-content: center; font-size: 14px; }
                        .secondary { background: #52616f; }
                        .danger { background: #b42318; }
                        .toolbar { display: flex; gap: 10px; align-items: end; margin-bottom: 14px; }
                        .toolbar label { flex: 1; max-width: 420px; }
                        table { width: 100%%; border-collapse: collapse; }
                        th, td { border-bottom: 1px solid #e4e8ee; padding: 10px; text-align: left; font-size: 14px; }
                        th { background: #f1f4f7; color: #40515f; }
                        .actions { display: flex; gap: 8px; flex-wrap: wrap; }
                        .empty { color: #6b7785; padding: 12px 0; }
                        @media (max-width: 760px) { form.grid { grid-template-columns: 1fr; } .toolbar { display: grid; } table { display: block; overflow-x: auto; } }
                    </style>
                </head>
                <body>
                    <header><h1>Student Management DBMS</h1></header>
                    <main>
                        <section>
                            <h2>%s</h2>
                            <form class="grid" method="post" action="%s">
                                %s
                                <label>Name <input name="name" required value="%s"></label>
                                <label>Email <input name="email" type="email" required value="%s"></label>
                                <label>Phone <input name="phone" required value="%s"></label>
                                <label>Department <input name="department" required value="%s"></label>
                                <label>Enrollment Year <input name="enrollmentYear" type="number" required value="%s"></label>
                                <button type="submit">%s</button>
                            </form>
                        </section>
                        <section>
                            <h2>Students</h2>
                            <form class="toolbar" method="get" action="/">
                                <label>Search <input name="search" value="%s" placeholder="Name, email, phone, department"></label>
                                <button type="submit">Search</button>
                                <a class="button secondary" href="/">Reset</a>
                            </form>
                            %s
                        </section>
                    </main>
                </body>
                </html>
                """.formatted(
                editStudent == null ? "Add Student" : "Edit Student #" + editStudent.id(),
                action,
                editStudent == null ? "" : hidden("id", String.valueOf(editStudent.id())),
                value(editStudent, Student::name),
                value(editStudent, Student::email),
                value(editStudent, Student::phone),
                value(editStudent, Student::department),
                editStudent == null ? "" : String.valueOf(editStudent.enrollmentYear()),
                submitText,
                escape(search),
                studentTable(students)
        );
    }

    private String studentTable(List<Student> students) {
        if (students.isEmpty()) {
            return "<div class=\"empty\">No students found.</div>";
        }

        StringBuilder rows = new StringBuilder();
        for (Student student : students) {
            rows.append("""
                    <tr>
                        <td>%d</td>
                        <td>%s</td>
                        <td>%s</td>
                        <td>%s</td>
                        <td>%s</td>
                        <td>%d</td>
                        <td class="actions">
                            <a class="button secondary" href="/?edit=%d">Edit</a>
                            <form method="post" action="/students/delete">
                                %s
                                <button class="danger" type="submit">Delete</button>
                            </form>
                        </td>
                    </tr>
                    """.formatted(
                    student.id(),
                    escape(student.name()),
                    escape(student.email()),
                    escape(student.phone()),
                    escape(student.department()),
                    student.enrollmentYear(),
                    student.id(),
                    hidden("id", String.valueOf(student.id()))
            ));
        }

        return """
                <table>
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Name</th>
                            <th>Email</th>
                            <th>Phone</th>
                            <th>Department</th>
                            <th>Year</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>%s</tbody>
                </table>
                """.formatted(rows);
    }

    private static String hidden(String name, String value) {
        return "<input type=\"hidden\" name=\"" + escape(name) + "\" value=\"" + escape(value) + "\">";
    }

    private static String value(Student student, StudentValue getter) {
        if (student == null) {
            return "";
        }
        return escape(getter.get(student));
    }

    private Map<String, String> readForm(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        return parseQuery(body);
    }

    private static Map<String, String> parseQuery(String query) {
        Map<String, String> values = new HashMap<>();
        if (query == null || query.isBlank()) {
            return values;
        }

        for (String pair : query.split("&")) {
            int separator = pair.indexOf('=');
            if (separator < 0) {
                values.put(decode(pair), "");
            } else {
                values.put(decode(pair.substring(0, separator)), decode(pair.substring(separator + 1)));
            }
        }
        return values;
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private static int parseInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            return defaultValue;
        }
    }

    private static String escape(String value) {
        return value == null ? "" : value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private String errorPage(Exception exception) {
        return "<h1>Application Error</h1><pre>" + escape(exception.getMessage()) + "</pre>";
    }

    private void redirect(HttpExchange exchange, String location) throws IOException {
        exchange.getResponseHeaders().add("Location", location);
        exchange.sendResponseHeaders(303, -1);
        exchange.close();
    }

    private void send(HttpExchange exchange, int status, String body, String contentType) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(bytes);
        }
    }

    @FunctionalInterface
    private interface StudentValue {
        String get(Student student);
    }
}
