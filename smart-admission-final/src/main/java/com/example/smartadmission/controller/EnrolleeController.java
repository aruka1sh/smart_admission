package com.example.smartadmission.controller;

import com.example.smartadmission.dto.EnrolleeDTO;
import com.example.smartadmission.model.Enrollee;
import com.example.smartadmission.model.User;
import com.example.smartadmission.service.EnrolleeService;
import com.example.smartadmission.service.FileStorageService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/enrollees")
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class EnrolleeController {

    private final EnrolleeService enrolleeService;
    private final FileStorageService fileStorageService;
    private final ObjectMapper objectMapper; // Добавили ObjectMapper

    public EnrolleeController(EnrolleeService enrolleeService,
                              FileStorageService fileStorageService,
                              ObjectMapper objectMapper) {
        this.enrolleeService = enrolleeService;
        this.fileStorageService = fileStorageService;
        this.objectMapper = objectMapper;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> createEnrollee(
            @RequestPart("enrollee") String enrolleeJson, // ← Принимаем как String!
            @RequestPart("certificate") MultipartFile certificate,
            @RequestPart(value = "quotaFiles", required = false) List<MultipartFile> quotaFiles,
            @AuthenticationPrincipal User user) {

        try {
            // 1. Проверка авторизации
            if (user == null) {
                return ResponseEntity.status(401).body("Вы не авторизованы");
            }

            // 2. Парсим JSON строку в EnrolleeDTO
            EnrolleeDTO enrolleeDTO = objectMapper.readValue(enrolleeJson, EnrolleeDTO.class);

            // 3. Сохраняем аттестат
            String certificatePath = fileStorageService.save(certificate);

            // 4. Сохраняем файлы квоты (если есть)
            List<String> quotaPaths = List.of();
            if (quotaFiles != null && !quotaFiles.isEmpty()) {
                quotaPaths = quotaFiles.stream()
                        .map(fileStorageService::save)
                        .collect(Collectors.toList());
            }

            // 5. Создаем заявку через сервис
            Enrollee createdEnrollee = enrolleeService.createEnrollee(
                    enrolleeDTO, certificatePath, quotaPaths, user
            );

            return ResponseEntity.ok(createdEnrollee);

        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            // Ошибка парсинга JSON
            return ResponseEntity.badRequest()
                    .body("Ошибка парсинга данных: " + e.getMessage());

        } catch (IllegalStateException e) {
            // Ошибка из EnrolleeService (например, "У пользователя уже есть заявка")
            return ResponseEntity.badRequest()
                    .body(e.getMessage());

        } catch (Exception e) {
            // Общая ошибка
            e.printStackTrace();
            return ResponseEntity.status(500)
                    .body("Внутренняя ошибка сервера: " + e.getMessage());
        }
    }

    @GetMapping("/ranking")
    public ResponseEntity<List<Enrollee>> getRanking() {
        return ResponseEntity.ok(enrolleeService.getRanking());
    }
}
