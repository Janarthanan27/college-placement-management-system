package com.college.placement.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "company_eligibility")
public class CompanyEligibility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false, unique = true)
    private Company company;

    @Column(name = "required_department", nullable = false, length = 255)
    private String requiredDepartment;

    @Column(name = "minimum_cgpa", nullable = false, precision = 4, scale = 2)
    private BigDecimal minimumCgpa;

    @Column(name = "max_allowed_backlogs", nullable = false)
    private Integer maxAllowedBacklogs;

    @Column(name = "required_graduation_year", nullable = false)
    private Integer requiredGraduationYear;

    @Column(name = "minimum_tenth_percentage", precision = 5, scale = 2)
    private BigDecimal minimumTenthPercentage = BigDecimal.ZERO;

    @Column(name = "minimum_twelfth_percentage", precision = 5, scale = 2)
    private BigDecimal minimumTwelfthPercentage = BigDecimal.ZERO;

    @Column(name = "allow_history_of_arrears", nullable = false)
    private boolean allowHistoryOfArrears = true;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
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
        this.minimumTenthPercentage = minimumTenthPercentage == null ? BigDecimal.ZERO : minimumTenthPercentage;
    }

    public BigDecimal getMinimumTwelfthPercentage() {
        return minimumTwelfthPercentage;
    }

    public void setMinimumTwelfthPercentage(BigDecimal minimumTwelfthPercentage) {
        this.minimumTwelfthPercentage = minimumTwelfthPercentage == null ? BigDecimal.ZERO : minimumTwelfthPercentage;
    }

    public boolean isAllowHistoryOfArrears() {
        return allowHistoryOfArrears;
    }

    public void setAllowHistoryOfArrears(boolean allowHistoryOfArrears) {
        this.allowHistoryOfArrears = allowHistoryOfArrears;
    }
}
