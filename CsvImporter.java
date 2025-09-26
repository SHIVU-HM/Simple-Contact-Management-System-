package com.example.contacts.io;

import com.example.contacts.model.Contact;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.ArrayList;
import java.util.List;

public class CsvImporter {

    public static List<Contact> importFrom(Path file) {
        List<Contact> list = new ArrayList<>();
        try (BufferedReader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line = r.readLine(); // header
            if (line == null) return list;

            while ((line = r.readLine()) != null) {
                String[] cols = parseCsvLine(line, 4);
                if (cols.length < 4) continue;
                String fullName = cols[1];
                String phone = cols[2];
                String email = cols[3];
                try {
                    Contact c = new Contact(fullName, phone, email);
                    list.add(c);
                } catch (IllegalArgumentException ex) {
                    // skip invalid rows
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to import CSV: " + e.getMessage(), e);
        }
        return list;
    }

    private static String[] parseCsvLine(String line, int expectedCols) {
        List<String> cols = new ArrayList<>(expectedCols);
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        sb.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    sb.append(ch);
                }
            } else {
                if (ch == ',') {
                    cols.add(sb.toString());
                    sb.setLength(0);
                } else if (ch == '"') {
                    inQuotes = true;
                } else {
                    sb.append(ch);
                }
            }
        }
        cols.add(sb.toString());
        return cols.toArray(new String[0]);
    }
}
