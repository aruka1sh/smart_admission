package com.example.smartadmission.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

@Service
public class TelegramService {

    @Value("${telegram.bot.token}")
    private String botToken;

    @Value("${telegram.chat.id}")
    private String chatId;

    private final RestTemplate restTemplate = new RestTemplate();

    public void sendMessage(String text) {
        try {
            String url = "https://api.telegram.org/bot" + botToken + "/sendMessage";

            // 1. Создаем заголовки, указывая, что отправляем форму
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            // 2. Создаем тело запроса (как будто заполняем форму)
            MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
            map.add("chat_id", chatId);
            map.add("text", text);
            map.add("parse_mode", "Markdown");

            // 3. Собираем запрос
            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(map, headers);

            // 4. Отправляем методом POST
            restTemplate.postForObject(url, request, String.class);

        } catch (Exception e) {
            System.err.println("Error sending message to Telegram: " + e.getMessage());
        }
    }
}

