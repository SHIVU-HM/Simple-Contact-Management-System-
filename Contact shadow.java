package com.example.contacts;

import com.example.contacts.repository.ContactRepository;
import com.example.contacts.repository.InMemoryContactRepository;
import com.example.contacts.service.ContactService;
import com.example.contacts.ui.ConsoleUI;

public class App {
    public static void main(String[] args) {
        ContactRepository repo = new InMemoryContactRepository();
        ContactService service = new ContactService(repo);
        ConsoleUI ui = new ConsoleUI(service);
        ui.start();
    }
}
