package com.example.contacts.io;

import com.example.contacts.model.Contact;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.List;

public class CsvExporter {

    public static int exportTo(Path file, List<Contact> contacts) {
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            try (BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                w.write("id,fullName,phone,email");
                w.newLine();
                for (Contact c : contacts) {
                    w.write(csv(c.getId()));
                    w.write(",");
                    w.write(csv(c.getFullName()));
                    w.write(",");
                    w.write(csv(c.getPhone()));
                    w.write(",");
                    w.write(csv(c.getEmail() == null ? "" : c.getEmail()));
                    w.newLine();
                }
            }
            return contacts.size();
        } catch (IOException e) {
            throw new RuntimeException("Failed to export CSV: " + e.getMessage(), e);
        }
    }

    private static String csv(String value) {
        if (value == null) return "";
        boolean needsQuote = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r");
        String v = value.replace("\"", "\"\"");
        return needsQuote ? "\"" + v + "\"" : v;
        }
}
