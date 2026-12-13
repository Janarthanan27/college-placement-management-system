package com.college.placement.service;

import com.college.placement.dto.EligibilityResultDto;
import com.college.placement.entity.Company;
import com.college.placement.entity.CompanyEligibility;
import com.college.placement.entity.Student;
import com.college.placement.repository.JobApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class EligibilityService {

    private final JobApplicationRepository jobApplicationRepository;

    public EligibilityService(JobApplicationRepository jobApplicationRepository) {
        this.jobApplicationRepository = jobApplicationRepository;
    }

    /**
     * Dynamically compares a student's academic record against a company's eligibility criteria
     * and collects human-readable reasons if the student does not qualify.
     */
    public EligibilityResultDto evaluateEligibility(Student student, Company company) {
        EligibilityResultDto result = new EligibilityResultDto();
        result.setStudentId(student.getId());
        result.setStudentName(student.getFullName());
        result.setRegistrationNumber(student.getRegistrationNumber());
        result.setStudentDepartment(student.getDepartment());
        result.setCompanyId(company.getId());
        result.setCompanyName(company.getCompanyName());
        result.setJobRole(company.getJobRole());

        boolean alreadyApplied = student.getId() != null && company.getId() != null
                && jobApplicationRepository.existsByStudentIdAndCompanyId(student.getId(), company.getId());
        result.setAlreadyApplied(alreadyApplied);
        result.setDeadlinePassed(company.getApplicationDeadline() != null
                && LocalDate.now().isAfter(company.getApplicationDeadline()));

        List<String> reasons = new ArrayList<>();
        CompanyEligibility criteria = company.getEligibility();

        if (!company.isActive()) {
            reasons.add("This recruitment drive is currently closed.");
        }

        if (criteria == null) {
            result.setEligible(reasons.isEmpty());
            result.setReasons(reasons);
            return result;
        }

        checkDepartment(student, criteria, reasons);
        checkGraduationYear(student, criteria, reasons);
        checkCgpa(student, criteria, reasons);
        checkBacklogs(student, criteria, reasons);
        checkBoardPercentages(student, criteria, reasons);
        checkHistoryOfArrears(student, criteria, reasons);

        result.setEligible(reasons.isEmpty());
        result.setReasons(reasons);
        return result;
    }

    public List<EligibilityResultDto> evaluateAllStudentsForCompany(List<Student> students, Company company) {
        List<EligibilityResultDto> results = new ArrayList<>();
        for (Student student : students) {
            results.add(evaluateEligibility(student, company));
        }
        return results;
    }

    public List<EligibilityResultDto> evaluateAllCompaniesForStudent(Student student, List<Company> companies) {
        List<EligibilityResultDto> results = new ArrayList<>();
        for (Company company : companies) {
            results.add(evaluateEligibility(student, company));
        }
        return results;
    }

    private void checkDepartment(Student student, CompanyEligibility criteria, List<String> reasons) {
        String requiredDept = criteria.getRequiredDepartment();
        if (requiredDept == null || requiredDept.isBlank() || "ALL".equalsIgnoreCase(requiredDept.trim())) {
            return;
        }
        if (student.getDepartment() == null || student.getDepartment().isBlank()) {
            reasons.add("Student department is not updated (required: " + requiredDept + ").");
            return;
        }
        String studentDept = student.getDepartment().trim();
        boolean matches = Arrays.stream(requiredDept.split(","))
                .map(String::trim)
                .anyMatch(dept -> dept.equalsIgnoreCase(studentDept) || "ALL".equalsIgnoreCase(dept));
        if (!matches) {
            reasons.add("Department mismatch (your department: " + studentDept + ", required: " + requiredDept + ").");
        }
    }

    private void checkGraduationYear(Student student, CompanyEligibility criteria, List<String> reasons) {
        if (criteria.getRequiredGraduationYear() == null) {
            return;
        }
        if (student.getGraduationYear() == null) {
            reasons.add("Graduation year is not updated (required: " + criteria.getRequiredGraduationYear() + ").");
        } else if (!student.getGraduationYear().equals(criteria.getRequiredGraduationYear())) {
            reasons.add("Graduation year mismatch (yours: " + student.getGraduationYear()
                    + ", required: " + criteria.getRequiredGraduationYear() + ").");
        }
    }

    private void checkCgpa(Student student, CompanyEligibility criteria, List<String> reasons) {
        if (criteria.getMinimumCgpa() == null) {
            return;
        }
        if (student.getCgpa() == null) {
            reasons.add("CGPA is not updated (minimum required: " + criteria.getMinimumCgpa() + ").");
        } else if (student.getCgpa().compareTo(criteria.getMinimumCgpa()) < 0) {
            reasons.add("CGPA " + student.getCgpa() + " is below minimum required " + criteria.getMinimumCgpa() + ".");
        }
    }

    private void checkBacklogs(Student student, CompanyEligibility criteria, List<String> reasons) {
        if (criteria.getMaxAllowedBacklogs() == null) {
            return;
        }
        int backlogs = student.getCurrentBacklogs() != null ? student.getCurrentBacklogs() : 0;
        if (backlogs > criteria.getMaxAllowedBacklogs()) {
            reasons.add("Active backlogs (" + backlogs + ") exceed maximum allowed ("
                    + criteria.getMaxAllowedBacklogs() + ").");
        }
    }

    private void checkBoardPercentages(Student student, CompanyEligibility criteria, List<String> reasons) {
        BigDecimal min10th = criteria.getMinimumTenthPercentage();
        if (min10th != null && min10th.compareTo(BigDecimal.ZERO) > 0) {
            if (student.getTenthPercentage() == null) {
                reasons.add("10th percentage is not updated (minimum required: " + min10th + "%).");
            } else if (student.getTenthPercentage().compareTo(min10th) < 0) {
                reasons.add("10th percentage (" + student.getTenthPercentage() + "%) is below " + min10th + "%.");
            }
        }

        BigDecimal min12th = criteria.getMinimumTwelfthPercentage();
        if (min12th != null && min12th.compareTo(BigDecimal.ZERO) > 0) {
            if (student.getTwelfthPercentage() == null) {
                reasons.add("12th percentage is not updated (minimum required: " + min12th + "%).");
            } else if (student.getTwelfthPercentage().compareTo(min12th) < 0) {
                reasons.add("12th percentage (" + student.getTwelfthPercentage() + "%) is below " + min12th + "%.");
            }
        }
    }

    private void checkHistoryOfArrears(Student student, CompanyEligibility criteria, List<String> reasons) {
        if (!criteria.isAllowHistoryOfArrears() && Boolean.TRUE.equals(student.getHistoryOfArrears())) {
            reasons.add("Company requires no history of arrears.");
        }
    }
}
