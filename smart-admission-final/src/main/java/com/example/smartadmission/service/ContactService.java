package com.example.smartadmission.service;

import com.example.smartadmission.model.ContactMessage;
import com.example.smartadmission.repository.ContactRepository;
import org.springframework.stereotype.Service;

@Service
public class ContactService {

    private final ContactRepository contactRepository;
    private final TelegramService telegramService;

    public ContactService(ContactRepository contactRepository, TelegramService telegramService) {
        this.contactRepository = contactRepository;
        this.telegramService = telegramService;
    }

    public ContactMessage saveMessage(ContactMessage message) {
        // 1. Сохраняем в базу данных
        ContactMessage savedMessage = contactRepository.save(message);

        // 2. Форматируем и отправляем в Telegram
        String text = "*Новое сообщение с сайта Smart Admission!*\n\n" +
                "*Имя:* " + message.getName() + "\n" +
                "*Email:* " + message.getEmail() + "\n" +
                "*Телефон:* " + (message.getPhone() != null && !message.getPhone().isEmpty() ? message.getPhone() : "Не указан") + "\n" +
                "*Роль:* " + (message.getRole() != null && !message.getRole().isEmpty() ? message.getRole() : "Не указана") + "\n\n" +
                "*Сообщение:*\n" + message.getMessage();

        telegramService.sendMessage(text);

        return savedMessage;
    }
}