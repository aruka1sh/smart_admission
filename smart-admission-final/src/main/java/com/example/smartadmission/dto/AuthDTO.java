package com.example.smartadmission.dto;

// Этот файл теперь просто "контейнер" для других DTO
public class AuthDTO {

    /** DTO для запроса на РЕГИСТРАЦИЮ */
    public static class RegisterRequest {
        private String name;
        private String email;
        private String password;

        // --- Геттеры и Сеттеры ---
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    /** DTO для запроса на ЛОГИН */
    public static class LoginRequest {
        private String email;
        private String password;

        // --- Геттеры и Сеттеры ---
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    /** DTO для ОТВЕТА на РЕГИСТРАЦИЮ */
    public static class AuthResponse {
        private Long id;
        private String name;
        private String email;
        private String message;

        // --- Геттеры и Сеттеры ---
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
}