package com.example.studentdbms;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class CsvExporter {
    private static final String HEADER = "ID,Name,Email,Phone,Department,Enrollment Year";

    private CsvExporter() {
    }

    public static String toCsv(List<Student> students) {
        StringBuilder csv = new StringBuilder(HEADER).append(System.lineSeparator());
        for (Student student : students) {
            csv.append(student.id()).append(',')
                    .append(escape(student.name())).append(',')
                    .append(escape(student.email())).append(',')
                    .append(escape(student.phone())).append(',')
                    .append(escape(student.department())).append(',')
                    .append(student.enrollmentYear())
                    .append(System.lineSeparator());
        }
        return csv.toString();
    }

    public static void exportToFile(List<Student> students, Path outputPath) throws IOException {
        Path parent = outputPath.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(outputPath, toCsv(students), StandardCharsets.UTF_8);
    }

    static String escape(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuotes = value.indexOf(',') >= 0
                || value.indexOf('"') >= 0
                || value.indexOf('\n') >= 0
                || value.indexOf('\r') >= 0;
        if (!needsQuotes) {
            return value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
