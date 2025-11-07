package com.example.smartadmission.dto;

// Этот DTO мы будем возвращать пользователю, когда он успешно войдет в систему
public class LoginResponseDTO {
    private String name;
    private String token;
    private String applicationStatus; // "NONE", "PENDING", "GRANT", "REJECTED" и т.д.

    public LoginResponseDTO(String name, String token, String applicationStatus) {
        this.name = name;
        this.token = token;
        this.applicationStatus = applicationStatus;
    }

    // --- Геттеры и Сеттеры ---

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getApplicationStatus() {
        return applicationStatus;
    }

    public void setApplicationStatus(String applicationStatus) {
        this.applicationStatus = applicationStatus;
    }
}