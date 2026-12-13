package com.college.placement.controller;

import com.college.placement.dto.CompanyDto;
import com.college.placement.dto.EligibilityResultDto;
import com.college.placement.entity.ApplicationStatus;
import com.college.placement.entity.Company;
import com.college.placement.entity.PlacementResult;
import com.college.placement.entity.Student;
import com.college.placement.entity.User;
import com.college.placement.exception.BusinessRuleException;
import com.college.placement.security.CustomUserDetails;
import com.college.placement.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/officer")
public class OfficerController {

    private final DashboardService dashboardService;
    private final StudentService studentService;
    private final CompanyService companyService;
    private final EligibilityService eligibilityService;
    private final JobApplicationService jobApplicationService;
    private final PlacementResultService placementResultService;
    private final UserService userService;
    private final CsvExportService csvExportService;

    public OfficerController(DashboardService dashboardService,
                             StudentService studentService,
                             CompanyService companyService,
                             EligibilityService eligibilityService,
                             JobApplicationService jobApplicationService,
                             PlacementResultService placementResultService,
                             UserService userService,
                             CsvExportService csvExportService) {
        this.dashboardService = dashboardService;
        this.studentService = studentService;
        this.companyService = companyService;
        this.eligibilityService = eligibilityService;
        this.jobApplicationService = jobApplicationService;
        this.placementResultService = placementResultService;
        this.userService = userService;
        this.csvExportService = csvExportService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", dashboardService.getOverallStats());
        model.addAttribute("upcomingDrives", companyService.getUpcomingDrives());
        model.addAttribute("recentApplications", jobApplicationService.getRecentApplications(6));
        model.addAttribute("placementResults", placementResultService.getAllPlacementResults());
        return "officer/dashboard";
    }

    @GetMapping("/students")
    public String listStudents(@RequestParam(required = false) String keyword,
                               @RequestParam(required = false) String department,
                               Model model) {
        model.addAttribute("students", studentService.searchStudents(keyword, department));
        model.addAttribute("keyword", keyword);
        model.addAttribute("department", department);
        model.addAttribute("departments", AuthController.DEPARTMENTS);
        return "officer/students";
    }

    @GetMapping("/companies")
    public String listCompanies(@RequestParam(required = false) String keyword,
                                @RequestParam(required = false) String department,
                                Model model) {
        List<CompanyDto> companies = companyService.searchCompanies(keyword, department)
                .stream()
                .map(companyService::toDto)
                .toList();
        model.addAttribute("companies", companies);
        model.addAttribute("keyword", keyword);
        model.addAttribute("department", department);
        model.addAttribute("departments", AuthController.DEPARTMENTS);
        return "officer/companies";
    }

    @GetMapping("/companies/new")
    public String newCompanyForm(Model model) {
        CompanyDto dto = new CompanyDto();
        dto.setActive(true);
        dto.setRequiredGraduationYear(2026);
        dto.setMaxAllowedBacklogs(0);
        model.addAttribute("companyDto", dto);
        model.addAttribute("departments", AuthController.DEPARTMENTS);
        model.addAttribute("isEdit", false);
        return "officer/company-form";
    }

    @PostMapping("/companies/new")
    public String createCompany(@Valid @ModelAttribute("companyDto") CompanyDto dto,
                                BindingResult bindingResult,
                                @AuthenticationPrincipal CustomUserDetails userDetails,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", AuthController.DEPARTMENTS);
            model.addAttribute("isEdit", false);
            return "officer/company-form";
        }
        try {
            User currentUser = userService.findByEmail(userDetails.getUsername());
            companyService.createCompany(dto, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "Company drive and eligibility criteria published.");
            return "redirect:/officer/companies";
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("departments", AuthController.DEPARTMENTS);
            model.addAttribute("isEdit", false);
            return "officer/company-form";
        }
    }

    @GetMapping("/companies/edit/{id}")
    public String editCompanyForm(@PathVariable Long id, Model model) {
        Company company = companyService.getCompanyById(id);
        model.addAttribute("companyDto", companyService.toDto(company));
        model.addAttribute("departments", AuthController.DEPARTMENTS);
        model.addAttribute("isEdit", true);
        return "officer/company-form";
    }

    @PostMapping("/companies/edit/{id}")
    public String updateCompany(@PathVariable Long id,
                                @Valid @ModelAttribute("companyDto") CompanyDto dto,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            dto.setId(id);
            model.addAttribute("departments", AuthController.DEPARTMENTS);
            model.addAttribute("isEdit", true);
            return "officer/company-form";
        }
        try {
            companyService.updateCompany(id, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Company drive updated successfully.");
            return "redirect:/officer/companies";
        } catch (BusinessRuleException ex) {
            dto.setId(id);
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("departments", AuthController.DEPARTMENTS);
            model.addAttribute("isEdit", true);
            return "officer/company-form";
        }
    }

    @GetMapping("/eligibility")
    public String checkEligibilityList(@RequestParam(required = false) Long companyId,
                                       @RequestParam(required = false, defaultValue = "ALL") String filter,
                                       Model model) {
        List<Company> companies = companyService.getAllCompanies();
        model.addAttribute("companies", companies);
        model.addAttribute("filter", filter);

        if (!companies.isEmpty()) {
            Long targetCompanyId = companyId != null ? companyId : companies.get(0).getId();
            Company selectedCompany = companyService.getCompanyById(targetCompanyId);
            List<Student> students = studentService.getAllStudents();
            List<EligibilityResultDto> evaluations = eligibilityService.evaluateAllStudentsForCompany(students, selectedCompany);

            long eligibleCount = evaluations.stream().filter(EligibilityResultDto::isEligible).count();
            long ineligibleCount = evaluations.size() - eligibleCount;

            List<EligibilityResultDto> filteredResults = evaluations.stream()
                    .filter(r -> "ELIGIBLE".equalsIgnoreCase(filter) ? r.isEligible()
                            : "INELIGIBLE".equalsIgnoreCase(filter) ? !r.isEligible() : true)
                    .toList();

            model.addAttribute("selectedCompany", selectedCompany);
            model.addAttribute("evaluations", filteredResults);
            model.addAttribute("eligibleCount", eligibleCount);
            model.addAttribute("ineligibleCount", ineligibleCount);
        }
        return "officer/eligibility";
    }

    @GetMapping("/applications")
    public String manageApplications(@RequestParam(required = false) Long companyId,
                                     @RequestParam(required = false) ApplicationStatus status,
                                     Model model) {
        model.addAttribute("applications", jobApplicationService.filterApplications(companyId, status));
        model.addAttribute("companies", companyService.getAllCompanies());
        model.addAttribute("statuses", ApplicationStatus.values());
        model.addAttribute("selectedCompanyId", companyId);
        model.addAttribute("selectedStatus", status);
        return "officer/applications";
    }

    @PostMapping("/applications/{id}/status")
    public String updateApplicationStatus(@PathVariable Long id,
                                          @RequestParam ApplicationStatus status,
                                          @RequestParam(required = false) String remarks,
                                          @RequestParam(required = false) Long filterCompanyId,
                                          @RequestParam(required = false) ApplicationStatus filterStatus,
                                          RedirectAttributes redirectAttributes) {
        jobApplicationService.updateApplicationStatus(id, status, remarks);
        redirectAttributes.addFlashAttribute("successMessage",
                "Application status updated to '" + status.getDisplayName() + "'.");
        if (filterCompanyId != null) {
            redirectAttributes.addAttribute("companyId", filterCompanyId);
        }
        if (filterStatus != null) {
            redirectAttributes.addAttribute("status", filterStatus);
        }
        return "redirect:/officer/applications";
    }

    @GetMapping("/reports")
    public String placementReports(Model model) {
        model.addAttribute("stats", dashboardService.getOverallStats());
        model.addAttribute("results", placementResultService.getAllPlacementResults());
        return "officer/reports";
    }

    @GetMapping("/reports/export/csv")
    public ResponseEntity<byte[]> exportCsv() {
        List<PlacementResult> results = placementResultService.getAllPlacementResults();
        byte[] csvBytes = csvExportService.exportPlacementResultsCsv(results);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=placement-report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvBytes);
    }
}
