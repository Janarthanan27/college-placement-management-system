package com.college.placement.service;

import com.college.placement.dto.CompanyDto;
import com.college.placement.entity.Company;
import com.college.placement.entity.CompanyEligibility;
import com.college.placement.entity.User;
import com.college.placement.exception.BusinessRuleException;
import com.college.placement.exception.ResourceNotFoundException;
import com.college.placement.repository.CompanyRepository;
import com.college.placement.repository.JobApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final JobApplicationRepository jobApplicationRepository;

    public CompanyService(CompanyRepository companyRepository,
                          JobApplicationRepository jobApplicationRepository) {
        this.companyRepository = companyRepository;
        this.jobApplicationRepository = jobApplicationRepository;
    }

    @Transactional(readOnly = true)
    public List<Company> getAllCompanies() {
        return companyRepository.findAllByOrderByDriveDateAsc();
    }

    @Transactional(readOnly = true)
    public List<Company> getUpcomingDrives() {
        return companyRepository.findByActiveTrueAndDriveDateGreaterThanEqualOrderByDriveDateAsc(LocalDate.now());
    }

    @Transactional(readOnly = true)
    public List<Company> searchCompanies(String keyword, String department) {
        String cleanKeyword = keyword == null ? null : keyword.trim();
        String cleanDept = department == null ? null : department.trim();
        return companyRepository.searchCompanies(cleanKeyword, cleanDept);
    }

    @Transactional(readOnly = true)
    public Company getCompanyById(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with ID: " + id));
    }

    public Company createCompany(CompanyDto dto, User createdBy) {
        validateDates(dto.getApplicationDeadline(), dto.getDriveDate());

        Company company = new Company();
        applyCompanyFields(company, dto);
        company.setCreatedBy(createdBy);

        CompanyEligibility eligibility = new CompanyEligibility();
        applyEligibilityFields(eligibility, dto);
        company.setEligibility(eligibility);

        return companyRepository.save(company);
    }

    public Company updateCompany(Long id, CompanyDto dto) {
        validateDates(dto.getApplicationDeadline(), dto.getDriveDate());
        Company company = getCompanyById(id);
        applyCompanyFields(company, dto);

        CompanyEligibility eligibility = company.getEligibility();
        if (eligibility == null) {
            eligibility = new CompanyEligibility();
            company.setEligibility(eligibility);
        }
        applyEligibilityFields(eligibility, dto);

        return companyRepository.save(company);
    }

    public void deleteCompany(Long id) {
        Company company = getCompanyById(id);
        companyRepository.delete(company);
    }

    @Transactional(readOnly = true)
    public CompanyDto toDto(Company company) {
        CompanyDto dto = new CompanyDto();
        dto.setId(company.getId());
        dto.setCompanyName(company.getCompanyName());
        dto.setJobRole(company.getJobRole());
        dto.setJobDescription(company.getJobDescription());
        dto.setPackageCtc(company.getPackageCtc());
        dto.setApplicationDeadline(company.getApplicationDeadline());
        dto.setDriveDate(company.getDriveDate());
        dto.setJobLocation(company.getJobLocation());
        dto.setActive(company.isActive());

        CompanyEligibility eligibility = company.getEligibility();
        if (eligibility != null) {
            dto.setRequiredDepartment(eligibility.getRequiredDepartment());
            dto.setMinimumCgpa(eligibility.getMinimumCgpa());
            dto.setMaxAllowedBacklogs(eligibility.getMaxAllowedBacklogs());
            dto.setRequiredGraduationYear(eligibility.getRequiredGraduationYear());
            dto.setMinimumTenthPercentage(eligibility.getMinimumTenthPercentage());
            dto.setMinimumTwelfthPercentage(eligibility.getMinimumTwelfthPercentage());
            dto.setAllowHistoryOfArrears(eligibility.isAllowHistoryOfArrears());
        }
        dto.setApplicantCount(jobApplicationRepository.countByCompanyId(company.getId()));
        return dto;
    }

    private void validateDates(LocalDate deadline, LocalDate driveDate) {
        if (deadline != null && driveDate != null && deadline.isAfter(driveDate)) {
            throw new BusinessRuleException("Application deadline cannot be after the placement drive date.");
        }
    }

    private void applyCompanyFields(Company company, CompanyDto dto) {
        company.setCompanyName(dto.getCompanyName().trim());
        company.setJobRole(dto.getJobRole().trim());
        company.setJobDescription(dto.getJobDescription() != null ? dto.getJobDescription().trim() : "");
        company.setPackageCtc(dto.getPackageCtc());
        company.setApplicationDeadline(dto.getApplicationDeadline());
        company.setDriveDate(dto.getDriveDate());
        company.setJobLocation(dto.getJobLocation().trim());
        company.setActive(dto.isActive());
    }

    private void applyEligibilityFields(CompanyEligibility eligibility, CompanyDto dto) {
        eligibility.setRequiredDepartment(dto.getRequiredDepartment().trim());
        eligibility.setMinimumCgpa(dto.getMinimumCgpa());
        eligibility.setMaxAllowedBacklogs(dto.getMaxAllowedBacklogs());
        eligibility.setRequiredGraduationYear(dto.getRequiredGraduationYear());
        eligibility.setMinimumTenthPercentage(dto.getMinimumTenthPercentage() != null ? dto.getMinimumTenthPercentage() : BigDecimal.ZERO);
        eligibility.setMinimumTwelfthPercentage(dto.getMinimumTwelfthPercentage() != null ? dto.getMinimumTwelfthPercentage() : BigDecimal.ZERO);
        eligibility.setAllowHistoryOfArrears(dto.isAllowHistoryOfArrears());
    }
}
