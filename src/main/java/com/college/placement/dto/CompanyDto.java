package com.college.placement.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CompanyDto {

    private Long id;

    @NotBlank(message = "Company name is required")
    @Size(max = 150, message = "Company name cannot exceed 150 characters")
    private String companyName;

    @NotBlank(message = "Job role is required")
    @Size(max = 150, message = "Job role cannot exceed 150 characters")
    private String jobRole;

    @Size(max = 4000, message = "Job description is too long")
    private String jobDescription;

    @NotNull(message = "Package (CTC) is required")
    @DecimalMin(value = "0.10", message = "Package (CTC) must be greater than 0")
    private BigDecimal packageCtc;

    @NotNull(message = "Application deadline is required")
    private LocalDate applicationDeadline;

    @NotNull(message = "Drive date is required")
    private LocalDate driveDate;

    @NotBlank(message = "Job location is required")
    @Size(max = 150, message = "Job location cannot exceed 150 characters")
    private String jobLocation;

    private boolean active = true;

    @NotBlank(message = "Required department is required (e.g., Information Technology or ALL)")
    private String requiredDepartment;

    @NotNull(message = "Minimum CGPA is required")
    @DecimalMin(value = "0.00", message = "Minimum CGPA cannot be negative")
    @DecimalMax(value = "10.00", message = "Minimum CGPA cannot exceed 10.00")
    private BigDecimal minimumCgpa;

    @NotNull(message = "Maximum allowed backlogs is required")
    @Min(value = 0, message = "Maximum allowed backlogs cannot be negative")
    @Max(value = 50, message = "Invalid backlog limit")
    private Integer maxAllowedBacklogs = 0;

    @NotNull(message = "Required graduation year is required")
    @Min(value = 2020, message = "Invalid graduation year")
    @Max(value = 2035, message = "Invalid graduation year")
    private Integer requiredGraduationYear = 2026;

    @DecimalMin(value = "0.00", message = "Minimum 10th percentage cannot be negative")
    @DecimalMax(value = "100.00", message = "Minimum 10th percentage cannot exceed 100")
    private BigDecimal minimumTenthPercentage = BigDecimal.ZERO;

    @DecimalMin(value = "0.00", message = "Minimum 12th percentage cannot be negative")
    @DecimalMax(value = "100.00", message = "Minimum 12th percentage cannot exceed 100")
    private BigDecimal minimumTwelfthPercentage = BigDecimal.ZERO;

    private boolean allowHistoryOfArrears = true;

    private long applicantCount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getJobRole() {
        return jobRole;
    }

    public void setJobRole(String jobRole) {
        this.jobRole = jobRole;
    }

    public String getJobDescription() {
        return jobDescription;
    }

    public void setJobDescription(String jobDescription) {
        this.jobDescription = jobDescription;
    }

    public BigDecimal getPackageCtc() {
        return packageCtc;
    }

    public void setPackageCtc(BigDecimal packageCtc) {
        this.packageCtc = packageCtc;
    }

    public LocalDate getApplicationDeadline() {
        return applicationDeadline;
    }

    public void setApplicationDeadline(LocalDate applicationDeadline) {
        this.applicationDeadline = applicationDeadline;
    }

    public LocalDate getDriveDate() {
        return driveDate;
    }

    public void setDriveDate(LocalDate driveDate) {
        this.driveDate = driveDate;
    }

    public String getJobLocation() {
        return jobLocation;
    }

    public void setJobLocation(String jobLocation) {
        this.jobLocation = jobLocation;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getRequiredDepartment() {
        return requiredDepartment;
    }

    public void setRequiredDepartment(String requiredDepartment) {
        this.requiredDepartment = requiredDepartment;
    }

    public BigDecimal getMinimumCgpa() {
        return minimumCgpa;
    }

    public void setMinimumCgpa(BigDecimal minimumCgpa) {
        this.minimumCgpa = minimumCgpa;
    }

    public Integer getMaxAllowedBacklogs() {
        return maxAllowedBacklogs;
    }

    public void setMaxAllowedBacklogs(Integer maxAllowedBacklogs) {
        this.maxAllowedBacklogs = maxAllowedBacklogs;
    }

    public Integer getRequiredGraduationYear() {
        return requiredGraduationYear;
    }

    public void setRequiredGraduationYear(Integer requiredGraduationYear) {
        this.requiredGraduationYear = requiredGraduationYear;
    }

    public BigDecimal getMinimumTenthPercentage() {
        return minimumTenthPercentage;
    }

    public void setMinimumTenthPercentage(BigDecimal minimumTenthPercentage) {
        this.minimumTenthPercentage = minimumTenthPercentage;
    }

    public BigDecimal getMinimumTwelfthPercentage() {
        return minimumTwelfthPercentage;
    }

    public void setMinimumTwelfthPercentage(BigDecimal minimumTwelfthPercentage) {
        this.minimumTwelfthPercentage = minimumTwelfthPercentage;
    }

    public boolean isAllowHistoryOfArrears() {
        return allowHistoryOfArrears;
    }

    public void setAllowHistoryOfArrears(boolean allowHistoryOfArrears) {
        this.allowHistoryOfArrears = allowHistoryOfArrears;
    }

    public long getApplicantCount() {
        return applicantCount;
    }

    public void setApplicantCount(long applicantCount) {
        this.applicantCount = applicantCount;
    }
}
