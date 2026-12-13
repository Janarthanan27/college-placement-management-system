package com.college.placement.service;

import com.college.placement.dto.DashboardStatsDto;
import com.college.placement.entity.ApplicationStatus;
import com.college.placement.entity.Company;
import com.college.placement.entity.PlacementResult;
import com.college.placement.entity.Student;
import com.college.placement.repository.CompanyRepository;
import com.college.placement.repository.JobApplicationRepository;
import com.college.placement.repository.PlacementResultRepository;
import com.college.placement.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final PlacementResultRepository placementResultRepository;
    private final EligibilityService eligibilityService;

    public DashboardService(StudentRepository studentRepository,
                            CompanyRepository companyRepository,
                            JobApplicationRepository jobApplicationRepository,
                            PlacementResultRepository placementResultRepository,
                            EligibilityService eligibilityService) {
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.jobApplicationRepository = jobApplicationRepository;
        this.placementResultRepository = placementResultRepository;
        this.eligibilityService = eligibilityService;
    }

    /**
     * Computes live placement metrics directly from database records.
     */
    public DashboardStatsDto getOverallStats() {
        DashboardStatsDto stats = new DashboardStatsDto();

        List<Student> students = studentRepository.findAll();
        List<Company> companies = companyRepository.findAll();
        List<Company> activeUpcoming = companyRepository.findByActiveTrueAndDriveDateGreaterThanEqualOrderByDriveDateAsc(LocalDate.now());
        List<PlacementResult> results = placementResultRepository.findAll();

        long totalStudents = students.size();
        long totalCompanies = companies.size();
        long placedStudents = placementResultRepository.countDistinctPlacedStudents();

        long eligibleStudentsCount = students.stream()
                .filter(student -> companies.stream()
                        .filter(Company::isActive)
                        .anyMatch(company -> eligibilityService.evaluateEligibility(student, company).isEligible()))
                .count();

        double placementPercentage = totalStudents == 0
                ? 0.0
                : BigDecimal.valueOf((placedStudents * 100.0) / totalStudents)
                        .setScale(1, RoundingMode.HALF_UP)
                        .doubleValue();

        BigDecimal highestCtc = results.stream()
                .map(PlacementResult::getOfferedCtc)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        BigDecimal averageCtc = BigDecimal.ZERO;
        if (!results.isEmpty()) {
            BigDecimal sum = results.stream()
                    .map(PlacementResult::getOfferedCtc)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            averageCtc = sum.divide(BigDecimal.valueOf(results.size()), 2, RoundingMode.HALF_UP);
        }

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (ApplicationStatus status : ApplicationStatus.values()) {
            byStatus.put(status.getDisplayName(), jobApplicationRepository.countByStatus(status));
        }

        stats.setTotalStudents(totalStudents);
        stats.setTotalCompanies(totalCompanies);
        stats.setActiveDrivesCount(activeUpcoming.size());
        stats.setTotalEligibleStudents(eligibleStudentsCount);
        stats.setTotalApplications(jobApplicationRepository.count());
        stats.setTotalPlacedStudents(placedStudents);
        stats.setTotalOffers(results.size());
        stats.setPlacementPercentage(placementPercentage);
        stats.setHighestPackageCtc(highestCtc);
        stats.setAveragePackageCtc(averageCtc);
        stats.setApplicationsByStatus(byStatus);

        return stats;
    }
}
