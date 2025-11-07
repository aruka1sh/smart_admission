package com.example.smartadmission.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "enrollees")
public class Enrollee {

    public enum Status {
        PENDING, GRANT, PAID, REJECTED
    }

    public enum ApplicationType {
        GRANT, PAID
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false, unique = true)
    private String iin;

    @Column(nullable = false)
    private String languageOfStudy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationType applicationType;

    @Column(nullable = false)
    private boolean hasQuota = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PENDING;

    @ElementCollection
    @MapKeyColumn(name = "subject")
    @Column(name = "grade")
    private Map<String, Integer> grades = new HashMap<>();

    @Column
    private double averageScore;

    @Column
    private double priorityScore;

    @Column
    private String certificateFileName;

    @Column
    private String quotaFilesPath;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    @CreationTimestamp
    private LocalDateTime createdAt;

    // ✅ ГЕТТЕРЫ ВСЕГО ЕДИНСТВЕННЫЙ РАЗ!
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getIin() {
        return iin;
    }

    public void setIin(String iin) {
        this.iin = iin;
    }

    public String getLanguageOfStudy() {
        return languageOfStudy;
    }

    public void setLanguageOfStudy(String languageOfStudy) {
        this.languageOfStudy = languageOfStudy;
    }

    public ApplicationType getApplicationType() {
        return applicationType;
    }

    public void setApplicationType(ApplicationType applicationType) {
        this.applicationType = applicationType;
    }

    public boolean isHasQuota() {
        return hasQuota;
    }

    public void setHasQuota(boolean hasQuota) {
        this.hasQuota = hasQuota;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Map<String, Integer> getGrades() {
        return grades;
    }

    public void setGrades(Map<String, Integer> grades) {
        this.grades = grades;
    }

    public double getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(double averageScore) {
        this.averageScore = averageScore;
    }

    public double getPriorityScore() {
        return priorityScore;
    }

    public void setPriorityScore(double priorityScore) {
        this.priorityScore = priorityScore;
    }

    public String getCertificateFileName() {
        return certificateFileName;
    }

    public void setCertificateFileName(String certificateFileName) {
        this.certificateFileName = certificateFileName;
    }

    public String getQuotaFilesPath() {
        return quotaFilesPath;
    }

    public void setQuotaFilesPath(String quotaFilesPath) {
        this.quotaFilesPath = quotaFilesPath;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
