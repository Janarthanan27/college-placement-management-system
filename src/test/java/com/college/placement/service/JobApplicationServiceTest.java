package com.college.placement.service;

import com.college.placement.dto.EligibilityResultDto;
import com.college.placement.entity.*;
import com.college.placement.exception.BusinessRuleException;
import com.college.placement.repository.JobApplicationRepository;
import com.college.placement.repository.PlacementResultRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobApplicationServiceTest {

    @Mock
    private JobApplicationRepository jobApplicationRepository;
    @Mock
    private PlacementResultRepository placementResultRepository;
    @Mock
    private StudentService studentService;
    @Mock
    private CompanyService companyService;
    @Mock
    private EligibilityService eligibilityService;

    @InjectMocks
    private JobApplicationService jobApplicationService;

    private Student student;
    private Company company;

    @BeforeEach
    void setUp() {
        student = new Student();
        student.setId(1L);
        student.setFullName("Sneha Patel");

        company = new Company();
        company.setId(2L);
        company.setCompanyName("Zoho Corporation");
        company.setJobRole("Member Technical Staff");
        company.setPackageCtc(new BigDecimal("8.50"));
        company.setApplicationDeadline(LocalDate.now().plusDays(5));
        company.setDriveDate(LocalDate.now().plusDays(12));
    }

    @Test
    void shouldApplySuccessfullyWhenEligibleAndNotDuplicate() {
        EligibilityResultDto eligibleResult = new EligibilityResultDto();
        eligibleResult.setEligible(true);

        when(studentService.getStudentById(1L)).thenReturn(student);
        when(companyService.getCompanyById(2L)).thenReturn(company);
        when(jobApplicationRepository.existsByStudentIdAndCompanyId(1L, 2L)).thenReturn(false);
        when(eligibilityService.evaluateEligibility(student, company)).thenReturn(eligibleResult);
        when(jobApplicationRepository.save(any(JobApplication.class))).thenAnswer(inv -> {
            JobApplication app = inv.getArgument(0);
            app.setId(100L);
            return app;
        });

        JobApplication saved = jobApplicationService.applyForCompany(1L, 2L);
        assertThat(saved.getStatus()).isEqualTo(ApplicationStatus.APPLIED);
        assertThat(saved.getStudent()).isEqualTo(student);
        assertThat(saved.getCompany()).isEqualTo(company);
    }

    @Test
    void shouldPreventDuplicateApplication() {
        when(studentService.getStudentById(1L)).thenReturn(student);
        when(companyService.getCompanyById(2L)).thenReturn(company);
        when(jobApplicationRepository.existsByStudentIdAndCompanyId(1L, 2L)).thenReturn(true);

        assertThatThrownBy(() -> jobApplicationService.applyForCompany(1L, 2L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("already applied");

        verify(jobApplicationRepository, never()).save(any());
    }

    @Test
    void shouldRejectIneligibleStudentApplication() {
        EligibilityResultDto ineligible = new EligibilityResultDto();
        ineligible.setEligible(false);
        ineligible.getReasons().add("CGPA 6.00 is below minimum required 7.00.");

        when(studentService.getStudentById(1L)).thenReturn(student);
        when(companyService.getCompanyById(2L)).thenReturn(company);
        when(jobApplicationRepository.existsByStudentIdAndCompanyId(1L, 2L)).thenReturn(false);
        when(eligibilityService.evaluateEligibility(student, company)).thenReturn(ineligible);

        assertThatThrownBy(() -> jobApplicationService.applyForCompany(1L, 2L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Not eligible");
    }

    @Test
    void shouldRejectExpiredDeadline() {
        company.setApplicationDeadline(LocalDate.now().minusDays(1));
        when(studentService.getStudentById(1L)).thenReturn(student);
        when(companyService.getCompanyById(2L)).thenReturn(company);
        when(jobApplicationRepository.existsByStudentIdAndCompanyId(1L, 2L)).thenReturn(false);

        assertThatThrownBy(() -> jobApplicationService.applyForCompany(1L, 2L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("deadline");
    }

    @Test
    void shouldCreatePlacementResultWhenStatusUpdatedToSelected() {
        JobApplication application = new JobApplication();
        application.setId(55L);
        application.setStudent(student);
        application.setCompany(company);
        application.setStatus(ApplicationStatus.HR_INTERVIEW);

        when(jobApplicationRepository.findById(55L)).thenReturn(Optional.of(application));
        when(jobApplicationRepository.save(any(JobApplication.class))).thenReturn(application);
        when(placementResultRepository.findByApplicationId(55L)).thenReturn(Optional.empty());

        jobApplicationService.updateApplicationStatus(55L, ApplicationStatus.SELECTED, "Final Offer");

        assertThat(application.getStatus()).isEqualTo(ApplicationStatus.SELECTED);
        verify(placementResultRepository, times(1)).save(any(PlacementResult.class));
    }

    @Test
    void shouldRemovePlacementResultWhenStatusChangedFromSelectedToRejected() {
        JobApplication application = new JobApplication();
        application.setId(55L);
        application.setStudent(student);
        application.setCompany(company);
        application.setStatus(ApplicationStatus.SELECTED);

        PlacementResult existingResult = new PlacementResult();
        existingResult.setId(9L);

        when(jobApplicationRepository.findById(55L)).thenReturn(Optional.of(application));
        when(jobApplicationRepository.save(any(JobApplication.class))).thenReturn(application);
        when(placementResultRepository.findByApplicationId(55L)).thenReturn(Optional.of(existingResult));

        jobApplicationService.updateApplicationStatus(55L, ApplicationStatus.REJECTED, "Withdrawn");

        verify(placementResultRepository, times(1)).delete(existingResult);
    }
}
