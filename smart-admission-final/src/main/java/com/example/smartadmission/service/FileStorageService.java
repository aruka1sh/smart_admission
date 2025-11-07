package com.example.smartadmission.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    // (Мы будем хранить файлы в папке 'uploads' в корне проекта)
    private final Path rootLocation = Paths.get("uploads");

    public FileStorageService() {
        // Создаем папку 'uploads', если ее нет
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize storage", e);
        }
    }

    // -------------------------------------------------------------------
    // 👇 ВОТ МЕТОД, КОТОРЫЙ ИЩЕТ EnrolleeController
    // -------------------------------------------------------------------
    public String save(MultipartFile file) {
        if (file.isEmpty()) {
            throw new RuntimeException("Failed to store empty file.");
        }

        try {
            // Генерируем уникальное имя файла
            String extension = ".pdf"; // (предполагаем, что всегда PDF)
            String originalFilename = file.getOriginalFilename();
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            String storedFilename = UUID.randomUUID().toString() + extension;
            Path destinationFile = this.rootLocation.resolve(storedFilename);

            // Копируем файл в папку 'uploads'
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
            }

            // Возвращаем уникальное имя, чтобы сохранить его в БД
            return storedFilename;

        } catch (IOException e) {
            throw new RuntimeException("Failed to store file.", e);
        }
    }
}