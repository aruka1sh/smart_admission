package com.example.smartadmission.dto;

import com.example.smartadmission.model.Enrollee;
import java.util.Map;

public class EnrolleeDTO {
    private String fullName;
    private String iin;
    private String languageOfStudy;
    private Map<String, Integer> grades;
    private Enrollee.ApplicationType applicationType;
    private boolean hasQuota;

    // --- Геттеры и Сеттеры ---
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getIin() { return iin; }
    public void setIin(String iin) { this.iin = iin; }
    public String getLanguageOfStudy() { return languageOfStudy; }
    public void setLanguageOfStudy(String languageOfStudy) { this.languageOfStudy = languageOfStudy; }
    public Map<String, Integer> getGrades() { return grades; }
    public void setGrades(Map<String, Integer> grades) { this.grades = grades; }
    public Enrollee.ApplicationType getApplicationType() { return applicationType; }
    public void setApplicationType(Enrollee.ApplicationType applicationType) { this.applicationType = applicationType; }
    public boolean isHasQuota() { return hasQuota; }
    public void setHasQuota(boolean hasQuota) { this.hasQuota = hasQuota; }
}