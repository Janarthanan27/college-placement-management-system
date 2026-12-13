package com.college.placement.service;

import com.college.placement.dto.EligibilityResultDto;
import com.college.placement.entity.Company;
import com.college.placement.entity.CompanyEligibility;
import com.college.placement.entity.Student;
import com.college.placement.repository.JobApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EligibilityServiceTest {

    @Mock
    private JobApplicationRepository jobApplicationRepository;

    @InjectMocks
    private EligibilityService eligibilityService;

    private Student student;
    private Company company;
    private CompanyEligibility criteria;

    @BeforeEach
    void setUp() {
        student = new Student();
        student.setId(1L);
        student.setFullName("Arjun Mehta");
        student.setRegistrationNumber("2022IT001");
        student.setDepartment("Information Technology");
        student.setGraduationYear(2026);
        student.setCgpa(new BigDecimal("8.40"));
        student.setTenthPercentage(new BigDecimal("90.00"));
        student.setTwelfthPercentage(new BigDecimal("88.00"));
        student.setCurrentBacklogs(0);
        student.setHistoryOfArrears(false);

        company = new Company();
        company.setId(10L);
        company.setCompanyName("Infosys");
        company.setJobRole("Systems Engineer");
        company.setActive(true);
        company.setApplicationDeadline(LocalDate.now().plusDays(10));
        company.setDriveDate(LocalDate.now().plusDays(20));

        criteria = new CompanyEligibility();
        criteria.setRequiredDepartment("Information Technology, Computer Science");
        criteria.setMinimumCgpa(new BigDecimal("7.00"));
        criteria.setMaxAllowedBacklogs(0);
        criteria.setRequiredGraduationYear(2026);
        criteria.setMinimumTenthPercentage(new BigDecimal("60.00"));
        criteria.setMinimumTwelfthPercentage(new BigDecimal("60.00"));
        criteria.setAllowHistoryOfArrears(true);
        company.setEligibility(criteria);

        when(jobApplicationRepository.existsByStudentIdAndCompanyId(1L, 10L)).thenReturn(false);
    }

    @Test
    void shouldReturnEligibleWhenAllConditionsMatch() {
        EligibilityResultDto result = eligibilityService.evaluateEligibility(student, company);
        assertThat(result.isEligible()).isTrue();
        assertThat(result.getStatusLabel()).isEqualTo("Eligible");
        assertThat(result.getReasons()).isEmpty();
    }

    @Test
    void shouldFailWhenCgpaIsBelowMinimum() {
        student.setCgpa(new BigDecimal("6.50"));
        EligibilityResultDto result = eligibilityService.evaluateEligibility(student, company);
        assertThat(result.isEligible()).isFalse();
        assertThat(result.getStatusLabel()).isEqualTo("Not Eligible");
        assertThat(result.getReasonSummary()).contains("CGPA");
    }

    @Test
    void shouldFailWhenBacklogsExceedLimit() {
        student.setCurrentBacklogs(2);
        EligibilityResultDto result = eligibilityService.evaluateEligibility(student, company);
        assertThat(result.isEligible()).isFalse();
        assertThat(result.getReasonSummary()).contains("Active backlogs");
    }

    @Test
    void shouldFailWhenDepartmentDoesNotMatch() {
        student.setDepartment("Mechanical Engineering");
        EligibilityResultDto result = eligibilityService.evaluateEligibility(student, company);
        assertThat(result.isEligible()).isFalse();
        assertThat(result.getReasonSummary()).contains("Department mismatch");
    }

    @Test
    void shouldPassWhenDepartmentIsAll() {
        criteria.setRequiredDepartment("ALL");
        student.setDepartment("Mechanical Engineering");
        EligibilityResultDto result = eligibilityService.evaluateEligibility(student, company);
        assertThat(result.isEligible()).isTrue();
    }

    @Test
    void shouldFailWhenGraduationYearDoesNotMatch() {
        student.setGraduationYear(2025);
        EligibilityResultDto result = eligibilityService.evaluateEligibility(student, company);
        assertThat(result.isEligible()).isFalse();
        assertThat(result.getReasonSummary()).contains("Graduation year mismatch");
    }

    @Test
    void shouldFailWhenHistoryOfArrearsNotAllowed() {
        criteria.setAllowHistoryOfArrears(false);
        student.setHistoryOfArrears(true);
        EligibilityResultDto result = eligibilityService.evaluateEligibility(student, company);
        assertThat(result.isEligible()).isFalse();
        assertThat(result.getReasonSummary()).contains("history of arrears");
    }
}
