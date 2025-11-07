package com.example.smartadmission.service;

import com.example.smartadmission.config.JwtService;
import com.example.smartadmission.dto.AuthDTO; // <-- ИМПОРТ ИЗМЕНИЛСЯ
import com.example.smartadmission.dto.LoginResponseDTO;
import com.example.smartadmission.model.Enrollee;
import com.example.smartadmission.model.User;
import com.example.smartadmission.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@SuppressWarnings("unused")
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final EnrolleeService enrolleeService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager,
                       EnrolleeService enrolleeService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.enrolleeService = enrolleeService;
    }

    // --- (Метод register - ИЗМЕНЕН) ---
    // Теперь он принимает DTO из контроллера
    public User register(AuthDTO.RegisterRequest request) {
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        // (Здесь можно добавить логику ролей, если нужно)
        return userRepository.save(user);
    }


    // --- (Метод login - ИЗМЕНЕН) ---
    // Теперь он принимает LoginRequest DTO
    public LoginResponseDTO login(AuthDTO.LoginRequest request) {

        // 1. Аутентификация
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // 2. Находим User
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + request.getEmail()));

        // 3. ИЩЕМ СТАТУС ЗАЯВКИ
        String status = enrolleeService.findByUser(user)
                .map(enrollee -> enrollee.getStatus().toString())
                .orElse("NONE"); // "NONE" если заявки нет

        // 4. Генерируем токен
        String token = jwtService.generateToken(user);

        // 5. Возвращаем НОВЫЙ DTO со статусом
        return new LoginResponseDTO(user.getName(), token, status);
    }
}