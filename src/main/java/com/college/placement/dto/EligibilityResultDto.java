package com.college.placement.dto;

import java.util.ArrayList;
import java.util.List;

public class EligibilityResultDto {

    private Long studentId;
    private String studentName;
    private String registrationNumber;
    private String studentDepartment;
    private Long companyId;
    private String companyName;
    private String jobRole;
    private boolean eligible;
    private boolean alreadyApplied;
    private boolean deadlinePassed;
    private List<String> reasons = new ArrayList<>();

    public String getStatusLabel() {
        return eligible ? "Eligible" : "Not Eligible";
    }

    public String getReasonSummary() {
        if (eligible) {
            return "Meets all eligibility criteria.";
        }
        return String.join("; ", reasons);
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getStudentDepartment() {
        return studentDepartment;
    }

    public void setStudentDepartment(String studentDepartment) {
        this.studentDepartment = studentDepartment;
    }

    public Long getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Long companyId) {
        this.companyId = companyId;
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

    public boolean isEligible() {
        return eligible;
    }

    public void setEligible(boolean eligible) {
        this.eligible = eligible;
    }

    public boolean isAlreadyApplied() {
        return alreadyApplied;
    }

    public void setAlreadyApplied(boolean alreadyApplied) {
        this.alreadyApplied = alreadyApplied;
    }

    public boolean isDeadlinePassed() {
        return deadlinePassed;
    }

    public void setDeadlinePassed(boolean deadlinePassed) {
        this.deadlinePassed = deadlinePassed;
    }

    public List<String> getReasons() {
        return reasons;
    }

    public void setReasons(List<String> reasons) {
        this.reasons = reasons;
    }
}
