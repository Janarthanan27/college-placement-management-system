package com.college.placement.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Column(length = 100)
    private String department;

    @Column(name = "registration_number", unique = true, length = 50)
    private String registrationNumber;

    @Column(name = "graduation_year")
    private Integer graduationYear;

    @Column(precision = 4, scale = 2)
    private BigDecimal cgpa;

    @Column(name = "tenth_percentage", precision = 5, scale = 2)
    private BigDecimal tenthPercentage;

    @Column(name = "twelfth_percentage", precision = 5, scale = 2)
    private BigDecimal twelfthPercentage;

    @Column(name = "current_backlogs", nullable = false)
    private Integer currentBacklogs = 0;

    @Column(name = "history_of_arrears", nullable = false)
    private Boolean historyOfArrears = false;

    @Column(name = "resume_url", length = 500)
    private String resumeUrl;

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<JobApplication> applications = new ArrayList<>();

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PlacementResult> placementResults = new ArrayList<>();

    /**
     * Calculates profile completion percentage across core personal and academic fields.
     */
    @Transient
    public int getProfileCompletionPercentage() {
        int totalFields = 9;
        int filled = 0;
        if (isNonBlank(fullName)) filled++;
        if (isNonBlank(phoneNumber)) filled++;
        if (isNonBlank(department)) filled++;
        if (isNonBlank(registrationNumber)) filled++;
        if (graduationYear != null) filled++;
        if (cgpa != null) filled++;
        if (tenthPercentage != null) filled++;
        if (twelfthPercentage != null) filled++;
        if (isNonBlank(resumeUrl)) filled++;
        return (int) Math.round((filled * 100.0) / totalFields);
    }

    private boolean isNonBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public Integer getGraduationYear() {
        return graduationYear;
    }

    public void setGraduationYear(Integer graduationYear) {
        this.graduationYear = graduationYear;
    }

    public BigDecimal getCgpa() {
        return cgpa;
    }

    public void setCgpa(BigDecimal cgpa) {
        this.cgpa = cgpa;
    }

    public BigDecimal getTenthPercentage() {
        return tenthPercentage;
    }

    public void setTenthPercentage(BigDecimal tenthPercentage) {
        this.tenthPercentage = tenthPercentage;
    }

    public BigDecimal getTwelfthPercentage() {
        return twelfthPercentage;
    }

    public void setTwelfthPercentage(BigDecimal twelfthPercentage) {
        this.twelfthPercentage = twelfthPercentage;
    }

    public Integer getCurrentBacklogs() {
        return currentBacklogs;
    }

    public void setCurrentBacklogs(Integer currentBacklogs) {
        this.currentBacklogs = currentBacklogs == null ? 0 : currentBacklogs;
    }

    public Boolean getHistoryOfArrears() {
        return historyOfArrears;
    }

    public void setHistoryOfArrears(Boolean historyOfArrears) {
        this.historyOfArrears = historyOfArrears != null && historyOfArrears;
    }

    public String getResumeUrl() {
        return resumeUrl;
    }

    public void setResumeUrl(String resumeUrl) {
        this.resumeUrl = resumeUrl;
    }

    public List<JobApplication> getApplications() {
        return applications;
    }

    public void setApplications(List<JobApplication> applications) {
        this.applications = applications;
    }

    public List<PlacementResult> getPlacementResults() {
        return placementResults;
    }

    public void setPlacementResults(List<PlacementResult> placementResults) {
        this.placementResults = placementResults;
    }
}
