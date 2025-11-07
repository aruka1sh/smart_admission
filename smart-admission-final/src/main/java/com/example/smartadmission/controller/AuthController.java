package com.example.smartadmission.controller;

import com.example.smartadmission.dto.AuthDTO;
import com.example.smartadmission.dto.LoginResponseDTO; // <-- Импорт
import com.example.smartadmission.model.User;
import com.example.smartadmission.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // --- (Метод register - ИСПРАВЛЕН) ---
    @PostMapping("/register")
    public ResponseEntity<AuthDTO.AuthResponse> register(@RequestBody AuthDTO.RegisterRequest request) {
        try {
            User registeredUser = authService.register(request);
            AuthDTO.AuthResponse response = new AuthDTO.AuthResponse();
            response.setId(registeredUser.getId());
            response.setName(registeredUser.getName());
            response.setEmail(registeredUser.getEmail());
            response.setMessage("User registered successfully");
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            AuthDTO.AuthResponse errorResponse = new AuthDTO.AuthResponse();
            errorResponse.setMessage(e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    // --- (Метод login - ИСПРАВЛЕН) ---
    // 👇 Возвращаемый тип изменен на LoginResponseDTO
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody AuthDTO.LoginRequest request) {
        // (Мы не оборачиваем в try-catch, т.к. AuthenticationManager
        // сам выбросит 401/403, если что-то не так)

        LoginResponseDTO response = authService.login(request);
        return ResponseEntity.ok(response);
    }
}