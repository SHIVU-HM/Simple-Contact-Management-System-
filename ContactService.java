package com.example.contacts.service;

import com.example.contacts.model.Contact;
import com.example.contacts.repository.ContactRepository;

import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

import com.example.contacts.io.CsvExporter;
import com.example.contacts.io.CsvImporter;

public class ContactService {

    public enum SortOption {
        NAME_ASC, NAME_DESC
    }

    private final ContactRepository repo;

    public ContactService(ContactRepository repo) {
        this.repo = repo;
    }

    public Contact create(String fullName, String phone, String email) {
        Contact candidate = new Contact(fullName, phone, email);
        if (repo.existsByNameAndPhone(candidate.getFullName(), candidate.getPhone(), null)) {
            throw new IllegalArgumentException("Duplicate contact (same name + phone)");
        }
        repo.save(candidate);
        return candidate;
    }

    public List<Contact> listAll(SortOption sortOption) {
        List<Contact> list = repo.findAll();
        Comparator<Contact> cmp = Comparator.comparing(c -> c.getFullName().toLowerCase());
        if (sortOption == SortOption.NAME_DESC) {
            cmp = cmp.reversed();
        }
        list.sort(cmp);
        return list;
    }

    public Optional<Contact> get(String id) {
        return repo.findById(id);
    }

    public Contact update(String id, String fullName, String phone, String email) {
        Contact existing = repo.findById(id).orElseThrow(() ->
                new NoSuchElementException("Contact not found: " + id));
        Contact updated = new Contact(existing.getId(), fullName, phone, email);
        if (repo.existsByNameAndPhone(updated.getFullName(), updated.getPhone(), existing.getId())) {
            throw new IllegalArgumentException("Duplicate contact (same name + phone)");
        }
        repo.save(updated);
        return updated;
    }

    public boolean delete(String id) {
        return repo.deleteById(id);
    }

    public List<Contact> search(String keyword) {
        if (keyword == null) keyword = "";
        String kw = keyword.trim().toLowerCase();
        if (kw.isEmpty()) return listAll(SortOption.NAME_ASC);

        return repo.findAll().stream()
                .filter(c -> c.getFullName().toLowerCase().contains(kw)
                        || c.getPhone().toLowerCase().contains(kw)
                        || (!c.getEmail().isBlank() && c.getEmail().toLowerCase().contains(kw)))
                .sorted(Comparator.comparing(c -> c.getFullName().toLowerCase()))
                .collect(Collectors.toList());
    }

    public int exportCsv(Path file) {
        List<Contact> all = listAll(SortOption.NAME_ASC);
        return CsvExporter.exportTo(file, all);
    }

    public int importCsv(Path file, boolean skipDuplicates) {
        List<Contact> imported = CsvImporter.importFrom(file);
        int count = 0;
        for (Contact c : imported) {
            if (repo.existsByNameAndPhone(c.getFullName(), c.getPhone(), null)) {
                if (skipDuplicates) continue;
                continue;
            }
            create(c.getFullName(), c.getPhone(), c.getEmail());
            count++;
        }
        return count;
    }
}
