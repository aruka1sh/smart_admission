package com.example.smartadmission.repository;

import com.example.smartadmission.model.Enrollee;
import com.example.smartadmission.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EnrolleeRepository extends JpaRepository<Enrollee, Long> {

    // Твой старый метод
    boolean existsByIin(String iin);

    // 👇 НОВЫЕ МЕТОДЫ 👇
    // Найти заявку по пользователю
    Optional<Enrollee> findByUser(User user);

    // Проверить, существует ли заявка у пользователя
    boolean existsByUser(User user);
}