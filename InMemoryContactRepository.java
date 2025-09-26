package com.example.contacts.repository;

import com.example.contacts.model.Contact;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InMemoryContactRepository implements ContactRepository {
    private final List<Contact> contacts = new ArrayList<>();

    @Override
    public List<Contact> findAll() {
        return new ArrayList<>(contacts);
    }

    @Override
    public Optional<Contact> findById(String id) {
        return contacts.stream().filter(c -> c.getId().equals(id)).findFirst();
    }

    @Override
    public List<Contact> findByNameContains(String namePart) {
        String kw = namePart == null ? "" : namePart.toLowerCase().trim();
        List<Contact> result = new ArrayList<>();
        for (Contact c : contacts) {
            if (c.getFullName().toLowerCase().contains(kw)) {
                result.add(c);
            }
        }
        return result;
    }

    @Override
    public void save(Contact contact) {
        for (int i = 0; i < contacts.size(); i++) {
            if (contacts.get(i).getId().equals(contact.getId())) {
                contacts.set(i, contact);
                return;
            }
        }
        contacts.add(contact);
    }

    @Override
    public boolean deleteById(String id) {
        return contacts.removeIf(c -> c.getId().equals(id));
    }

    @Override
    public boolean existsByNameAndPhone(String fullName, String phone, String excludeId) {
        String n = (fullName == null ? "" : fullName.trim().toLowerCase());
        String p = (phone == null ? "" : phone.trim());
        for (Contact c : contacts) {
            if (excludeId != null && c.getId().equals(excludeId)) continue;
            if (c.getFullName().toLowerCase().equals(n) && c.getPhone().equals(p)) {
                return true;
            }
        }
        return false;
    }
}
