package com.pixelmetrics.io;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class CsvExporter {

    public void exportToCsv(File destination, List<String> headers, List<List<String>> rows) throws IOException {
        if (destination == null) {
            throw new IllegalArgumentException("Destination file cannot be null.");
        }
        if (headers == null || headers.isEmpty()) {
            throw new IllegalArgumentException("CSV headers cannot be empty.");
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(destination, StandardCharsets.UTF_8))) {
            writer.write(formatCsvRow(headers));
            writer.newLine();

            if (rows != null) {
                for (List<String> row : rows) {
                    writer.write(formatCsvRow(row));
                    writer.newLine();
                }
            }
        }
    }

    private String formatCsvRow(List<String> fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escapeCsvField(fields.get(i)));
        }
        return sb.toString();
    }

    private String escapeCsvField(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuotes = value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r");
        if (needsQuotes) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
