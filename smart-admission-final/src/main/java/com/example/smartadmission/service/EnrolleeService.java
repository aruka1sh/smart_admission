package com.example.smartadmission.service;

import com.example.smartadmission.dto.EnrolleeDTO;
import com.example.smartadmission.model.Enrollee;
import com.example.smartadmission.model.User; // <-- НОВЫЙ ИМПОРТ
import com.example.smartadmission.repository.EnrolleeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class EnrolleeService {

    private final EnrolleeRepository enrolleeRepository;

    // Квоты
    private static final int KAZ_GRANT_QUOTA = 40;
    private static final int RUS_GRANT_QUOTA = 60;
    private static final int KAZ_PAID_QUOTA  = 20;
    private static final int RUS_PAID_QUOTA  = 80;

    public EnrolleeService(EnrolleeRepository enrolleeRepository) {
        this.enrolleeRepository = enrolleeRepository;
    }

    @Transactional
    // 👇 ИЗМЕНЕНИЕ 1: Добавили 'User user'
    public Enrollee createEnrollee(EnrolleeDTO enrolleeDTO,
                                   String certificatePath,
                                   List<String> quotaPaths,
                                   User user) { // <-- НОВЫЙ АРГУМЕНТ

        // 👇 ИЗМЕНЕНИЕ 2: Проверяем, что у юзера еще нет заявки
        if (enrolleeRepository.existsByUser(user)) {
            throw new IllegalStateException("У этого пользователя уже есть заявка");
        }

        // (Опционально) можно оставить и проверку по ИИН
        if (enrolleeRepository.existsByIin(enrolleeDTO.getIin())) {
            throw new IllegalStateException("Заявка с таким ИИН уже существует");
        }

        Enrollee enrollee = new Enrollee();
        enrollee.setFullName(enrolleeDTO.getFullName());
        enrollee.setIin(enrolleeDTO.getIin());
        enrollee.setLanguageOfStudy(enrolleeDTO.getLanguageOfStudy());
        enrollee.setGrades(enrolleeDTO.getGrades());
        enrollee.setApplicationType(enrolleeDTO.getApplicationType());
        enrollee.setHasQuota(enrolleeDTO.isHasQuota());
        enrollee.setCertificateFileName(certificatePath);
        if (quotaPaths != null && !quotaPaths.isEmpty()) {
            enrollee.setQuotaFilesPath(String.join(";", quotaPaths));
        }
        enrollee.setStatus(Enrollee.Status.PENDING);

        // 👇 ИЗМЕНЕНИЕ 3: Сохраняем связь
        enrollee.setUser(user);

        calculateScores(enrollee);
        return enrolleeRepository.save(enrollee);
    }

    // 👇 НОВЫЙ МЕТОД (нужен для AuthService)
    public Optional<Enrollee> findByUser(User user) {
        return enrolleeRepository.findByUser(user);
    }

    // --- (Остальной твой код без изменений) ---

    private void calculateScores(Enrollee enrollee) {
        Map<String, Integer> grades = enrollee.getGrades() == null ? Map.of() : enrollee.getGrades();
        double average = grades.values().stream()
                .mapToInt(Integer::intValue).average().orElse(0.0);
        enrollee.setAverageScore(average);
        List<String> prioritySubjects = "kz".equalsIgnoreCase(enrollee.getLanguageOfStudy())
                ? List.of("Информатика", "Математика", "Казахский язык")
                : List.of("Информатика", "Математика", "Русский язык");
        double prioritySum = 0;
        int count = 0;
        for (String s : prioritySubjects) {
            if (grades.containsKey(s)) {
                prioritySum += grades.get(s);
                count++;
            }
        }
        enrollee.setPriorityScore(count > 0 ? (prioritySum / count) : 0);
    }

    public List<Enrollee> getAllEnrollees() {
        return enrolleeRepository.findAll();
    }

    public List<Enrollee> getRanking() {
        return enrolleeRepository.findAll().stream()
                .sorted(
                        Comparator.comparing(Enrollee::isHasQuota).reversed()
                                .thenComparing(Enrollee::getPriorityScore).reversed()
                                .thenComparing(Enrollee::getAverageScore).reversed()
                                .thenComparing(Enrollee::getCreatedAt)
                ).collect(Collectors.toList());
    }

    @Transactional
    public void distributeAll() {
        List<Enrollee> allEnrollees = enrolleeRepository.findAll();

        List<Enrollee> kazGrantApplicants = filter(allEnrollees, "kz", Enrollee.ApplicationType.GRANT);
        List<Enrollee> rusGrantApplicants = filter(allEnrollees, "ru", Enrollee.ApplicationType.GRANT);
        List<Enrollee> kazPaidApplicants  = filter(allEnrollees, "kz", Enrollee.ApplicationType.PAID);
        List<Enrollee> rusPaidApplicants  = filter(allEnrollees, "ru", Enrollee.ApplicationType.PAID);

        distributeGroup(kazGrantApplicants, KAZ_GRANT_QUOTA, true);
        distributeGroup(rusGrantApplicants, RUS_GRANT_QUOTA, true);
        distributeGroup(kazPaidApplicants,  KAZ_PAID_QUOTA,  false);
        distributeGroup(rusPaidApplicants,  RUS_PAID_QUOTA,  false);
    }

    private List<Enrollee> filter(List<Enrollee> list, String lang, Enrollee.ApplicationType type) {
        return list.stream()
                .filter(e -> lang.equalsIgnoreCase(e.getLanguageOfStudy()) && type.equals(e.getApplicationType()))
                .collect(Collectors.toList());
    }

    private void distributeGroup(List<Enrollee> applicants, int quota, boolean isGrant) {
        applicants.sort(
                Comparator.comparing(Enrollee::isHasQuota).reversed()
                        .thenComparing(Enrollee::getPriorityScore).reversed()
                        .thenComparing(Enrollee::getAverageScore).reversed()
                        .thenComparing(Enrollee::getCreatedAt)
        );

        for (int i = 0; i < applicants.size(); i++) {
            Enrollee enrollee = applicants.get(i);
            if (i < quota) {
                enrollee.setStatus(isGrant ? Enrollee.Status.GRANT : Enrollee.Status.PAID);
            } else {
                enrollee.setStatus(Enrollee.Status.REJECTED);
            }
            enrolleeRepository.save(enrollee);
        }
    }
}