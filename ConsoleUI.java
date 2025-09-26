package com.example.contacts.ui;

import com.example.contacts.model.Contact;
import com.example.contacts.service.ContactService;

import java.nio.file.Path;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Scanner;

public class ConsoleUI {
    private final ContactService service;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleUI(ContactService service) {
        this.service = service;
    }

    public void start() {
        while (true) {
            printMenu();
            String choice = prompt("Choose an option");
            switch (choice) {
                case "1":
                    addContact();
                    break;
                case "2":
                    listContacts();
                    break;
                case "3":
                    searchContacts();
                    break;
                case "4":
                    updateContact();
                    break;
                case "5":
                    deleteContact();
                    break;
                case "6":
                    exportCsv();
                    break;
                case "7":
                    importCsv();
                    break;
                case "8":
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Invalid option.");
            }
            System.out.println();
        }
    }

    private void printMenu() {
        System.out.println("==== Contact Manager ====");
        System.out.println("1) Add contact");
        System.out.println("2) List contacts");
        System.out.println("3) Search contacts");
        System.out.println("4) Update contact");
        System.out.println("5) Delete contact");
        System.out.println("6) Export to CSV");
        System.out.println("7) Import from CSV");
        System.out.println("8) Exit");
    }

    private String prompt(String label) {
        System.out.print(label + ": ");
        return scanner.nextLine();
    }

    private void addContact() {
        try {
            String name = prompt("Full name");
            String phone = prompt("Phone");
            String email = prompt("Email (optional)");
            Contact c = service.create(name, phone, email);
            System.out.println("Added: " + c);
        } catch (IllegalArgumentException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    private void listContacts() {
        List<Contact> list = service.listAll(ContactService.SortOption.NAME_ASC);
        if (list.isEmpty()) {
            System.out.println("(no contacts)");
            return;
        }
        for (Contact c : list) {
            System.out.println(c);
        }
    }

    private void searchContacts() {
        String kw = prompt("Keyword");
        List<Contact> list = service.search(kw);
        if (list.isEmpty()) {
            System.out.println("(no matches)");
            return;
        }
        for (Contact c : list) {
            System.out.println(c);
        }
    }

    private void updateContact() {
        String id = prompt("Contact id");
        Optional<Contact> existing = service.get(id);
        if (existing.isEmpty()) {
            System.out.println("Not found.");
            return;
        }
        Contact c = existing.get();
        System.out.println("Current: " + c);
        System.out.println("Press Enter to keep current value.");
        String name = prompt("Full name [" + c.getFullName() + "]");
        String phone = prompt("Phone [" + c.getPhone() + "]");
        String email = prompt("Email [" + (c.getEmail().isBlank() ? "-" : c.getEmail()) + "]");

        String newName = name.isBlank() ? c.getFullName() : name;
        String newPhone = phone.isBlank() ? c.getPhone() : phone;
        String newEmail = email.isBlank() ? c.getEmail() : email;

        try {
            Contact updated = service.update(id, newName, newPhone, newEmail);
            System.out.println("Updated: " + updated);
        } catch (IllegalArgumentException ex) {
            System.out.println("Error: " + ex.getMessage());
        } catch (NoSuchElementException ex) {
            System.out.println("Not found.");
        }
    }

    private void deleteContact() {
        String id = prompt("Contact id");
        String confirm = prompt("Are you sure? (y/n)");
        if (!confirm.equalsIgnoreCase("y")) {
            System.out.println("Cancelled.");
            return;
        }
        boolean ok = service.delete(id);
        System.out.println(ok ? "Deleted." : "Not found.");
    }

    private void exportCsv() {
        String path = prompt("Path to export (e.g. contacts.csv)");
        try {
            int n = service.exportCsv(Path.of(path));
            System.out.println("Exported " + n + " contacts to " + path);
        } catch (RuntimeException ex) {
            System.out.println("Export failed: " + ex.getMessage());
        }
    }

    private void importCsv() {
        String path = prompt("Path to import (e.g. contacts.csv)");
        String skip = prompt("Skip duplicates? (y/n)");
        boolean skipDup = skip.equalsIgnoreCase("y");
        try {
            int n = service.importCsv(Path.of(path), skipDup);
            System.out.println("Imported " + n + " contacts from " + path);
        } catch (RuntimeException ex) {
            System.out.println("Import failed: " + ex.getMessage());
        }
    }
}
