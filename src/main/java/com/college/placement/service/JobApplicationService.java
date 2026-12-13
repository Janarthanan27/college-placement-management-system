package com.college.placement.service;

import com.college.placement.dto.EligibilityResultDto;
import com.college.placement.dto.JobApplicationDto;
import com.college.placement.entity.*;
import com.college.placement.exception.BusinessRuleException;
import com.college.placement.exception.ResourceNotFoundException;
import com.college.placement.repository.JobApplicationRepository;
import com.college.placement.repository.PlacementResultRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class JobApplicationService {

    private final JobApplicationRepository jobApplicationRepository;
    private final PlacementResultRepository placementResultRepository;
    private final StudentService studentService;
    private final CompanyService companyService;
    private final EligibilityService eligibilityService;

    public JobApplicationService(JobApplicationRepository jobApplicationRepository,
                                 PlacementResultRepository placementResultRepository,
                                 StudentService studentService,
                                 CompanyService companyService,
                                 EligibilityService eligibilityService) {
        this.jobApplicationRepository = jobApplicationRepository;
        this.placementResultRepository = placementResultRepository;
        this.studentService = studentService;
        this.companyService = companyService;
        this.eligibilityService = eligibilityService;
    }

    public JobApplication applyForCompany(Long studentId, Long companyId) {
        Student student = studentService.getStudentById(studentId);
        Company company = companyService.getCompanyById(companyId);

        if (jobApplicationRepository.existsByStudentIdAndCompanyId(studentId, companyId)) {
            throw new BusinessRuleException("Duplicate application: you have already applied for " + company.getCompanyName() + ".");
        }

        if (company.getApplicationDeadline() != null && LocalDate.now().isAfter(company.getApplicationDeadline())) {
            throw new BusinessRuleException("Application deadline for " + company.getCompanyName() + " has passed.");
        }

        EligibilityResultDto eligibility = eligibilityService.evaluateEligibility(student, company);
        if (!eligibility.isEligible()) {
            throw new BusinessRuleException("Not eligible for " + company.getCompanyName() + ": " + eligibility.getReasonSummary());
        }

        JobApplication application = new JobApplication();
        application.setStudent(student);
        application.setCompany(company);
        application.setApplicationDate(LocalDateTime.now());
        application.setStatus(ApplicationStatus.APPLIED);
        application.setRemarks("Application submitted successfully.");

        return jobApplicationRepository.save(application);
    }

    public JobApplication updateApplicationStatus(Long applicationId, ApplicationStatus newStatus, String remarks) {
        JobApplication application = jobApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with ID: " + applicationId));

        application.setStatus(newStatus);
        if (remarks != null && !remarks.isBlank()) {
            application.setRemarks(remarks.trim());
        }
        JobApplication saved = jobApplicationRepository.save(application);

        syncPlacementResult(saved, newStatus, remarks);
        return saved;
    }

    private void syncPlacementResult(JobApplication application, ApplicationStatus status, String remarks) {
        if (status == ApplicationStatus.SELECTED) {
            PlacementResult result = placementResultRepository.findByApplicationId(application.getId())
                    .orElseGet(PlacementResult::new);
            result.setApplication(application);
            result.setStudent(application.getStudent());
            result.setCompany(application.getCompany());
            result.setOfferedCtc(application.getCompany().getPackageCtc());
            result.setJobRole(application.getCompany().getJobRole());
            if (result.getSelectionDate() == null) {
                result.setSelectionDate(LocalDate.now());
            }
            result.setRemarks((remarks != null && !remarks.isBlank()) ? remarks.trim() : "Selected in campus placement drive.");
            placementResultRepository.save(result);
        } else {
            placementResultRepository.findByApplicationId(application.getId())
                    .ifPresent(placementResultRepository::delete);
        }
    }

    @Transactional(readOnly = true)
    public List<JobApplicationDto> getApplicationsByStudent(Long studentId) {
        return jobApplicationRepository.findByStudentIdOrderByApplicationDateDesc(studentId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<JobApplicationDto> filterApplications(Long companyId, ApplicationStatus status) {
        return jobApplicationRepository.filterApplications(companyId, status)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<JobApplicationDto> getRecentApplications(int limit) {
        return jobApplicationRepository.findRecentApplications()
                .stream()
                .limit(limit)
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public JobApplicationDto toDto(JobApplication app) {
        JobApplicationDto dto = new JobApplicationDto();
        dto.setId(app.getId());
        dto.setStudentId(app.getStudent().getId());
        dto.setStudentName(app.getStudent().getFullName());
        dto.setRegistrationNumber(app.getStudent().getRegistrationNumber());
        dto.setDepartment(app.getStudent().getDepartment());
        dto.setCgpa(app.getStudent().getCgpa());
        dto.setCompanyId(app.getCompany().getId());
        dto.setCompanyName(app.getCompany().getCompanyName());
        dto.setJobRole(app.getCompany().getJobRole());
        dto.setPackageCtc(app.getCompany().getPackageCtc());
        dto.setDriveDate(app.getCompany().getDriveDate());
        dto.setApplicationDate(app.getApplicationDate());
        dto.setStatus(app.getStatus());
        dto.setStatusDisplayName(app.getStatus().getDisplayName());
        dto.setStatusBadgeClass(app.getStatus().getBadgeClass());
        dto.setRemarks(app.getRemarks());
        dto.setUpdatedAt(app.getUpdatedAt());
        return dto;
    }
}
