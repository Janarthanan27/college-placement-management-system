package com.college.placement.controller;

import com.college.placement.dto.CompanyDto;
import com.college.placement.dto.OfficerAccountRequest;
import com.college.placement.dto.StudentProfileDto;
import com.college.placement.entity.ApplicationStatus;
import com.college.placement.entity.Company;
import com.college.placement.entity.PlacementResult;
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
@RequestMapping("/admin")
public class AdminController {

    private final DashboardService dashboardService;
    private final StudentService studentService;
    private final CompanyService companyService;
    private final JobApplicationService jobApplicationService;
    private final PlacementResultService placementResultService;
    private final UserService userService;
    private final CsvExportService csvExportService;

    public AdminController(DashboardService dashboardService,
                           StudentService studentService,
                           CompanyService companyService,
                           JobApplicationService jobApplicationService,
                           PlacementResultService placementResultService,
                           UserService userService,
                           CsvExportService csvExportService) {
        this.dashboardService = dashboardService;
        this.studentService = studentService;
        this.companyService = companyService;
        this.jobApplicationService = jobApplicationService;
        this.placementResultService = placementResultService;
        this.userService = userService;
        this.csvExportService = csvExportService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", dashboardService.getOverallStats());
        model.addAttribute("recentApplications", jobApplicationService.getRecentApplications(6));
        model.addAttribute("upcomingDrives", companyService.getUpcomingDrives());
        model.addAttribute("recentPlacements", placementResultService.getAllPlacementResults());
        return "admin/dashboard";
    }

    // ==================== STUDENT MANAGEMENT ====================

    @GetMapping("/students")
    public String listStudents(@RequestParam(required = false) String keyword,
                               @RequestParam(required = false) String department,
                               Model model) {
        model.addAttribute("students", studentService.searchStudents(keyword, department));
        model.addAttribute("keyword", keyword);
        model.addAttribute("department", department);
        model.addAttribute("departments", AuthController.DEPARTMENTS);
        return "admin/students";
    }

    @GetMapping("/students/new")
    public String newStudentForm(Model model) {
        StudentProfileDto dto = new StudentProfileDto();
        dto.setGraduationYear(2026);
        dto.setCurrentBacklogs(0);
        dto.setHistoryOfArrears(false);
        model.addAttribute("studentDto", dto);
        model.addAttribute("departments", AuthController.DEPARTMENTS);
        model.addAttribute("isEdit", false);
        return "admin/student-form";
    }

    @PostMapping("/students/new")
    public String createStudent(@Valid @ModelAttribute("studentDto") StudentProfileDto dto,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", AuthController.DEPARTMENTS);
            model.addAttribute("isEdit", false);
            return "admin/student-form";
        }
        try {
            studentService.createStudentByAdmin(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Student record added successfully.");
            return "redirect:/admin/students";
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("departments", AuthController.DEPARTMENTS);
            model.addAttribute("isEdit", false);
            return "admin/student-form";
        }
    }

    @GetMapping("/students/edit/{id}")
    public String editStudentForm(@PathVariable Long id, Model model) {
        model.addAttribute("studentDto", studentService.toDto(studentService.getStudentById(id)));
        model.addAttribute("departments", AuthController.DEPARTMENTS);
        model.addAttribute("isEdit", true);
        return "admin/student-form";
    }

    @PostMapping("/students/edit/{id}")
    public String updateStudent(@PathVariable Long id,
                                @Valid @ModelAttribute("studentDto") StudentProfileDto dto,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            dto.setId(id);
            model.addAttribute("departments", AuthController.DEPARTMENTS);
            model.addAttribute("isEdit", true);
            return "admin/student-form";
        }
        try {
            studentService.updateStudentProfile(id, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Student record updated successfully.");
            return "redirect:/admin/students";
        } catch (BusinessRuleException ex) {
            dto.setId(id);
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("departments", AuthController.DEPARTMENTS);
            model.addAttribute("isEdit", true);
            return "admin/student-form";
        }
    }

    @PostMapping("/students/delete/{id}")
    public String deleteStudent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        studentService.deleteStudent(id);
        redirectAttributes.addFlashAttribute("successMessage", "Student record deleted successfully.");
        return "redirect:/admin/students";
    }

    // ==================== COMPANY MANAGEMENT ====================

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
        return "admin/companies";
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
        return "admin/company-form";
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
            return "admin/company-form";
        }
        try {
            User currentUser = userService.findByEmail(userDetails.getUsername());
            companyService.createCompany(dto, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "Company drive added successfully.");
            return "redirect:/admin/companies";
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("departments", AuthController.DEPARTMENTS);
            model.addAttribute("isEdit", false);
            return "admin/company-form";
        }
    }

    @GetMapping("/companies/edit/{id}")
    public String editCompanyForm(@PathVariable Long id, Model model) {
        Company company = companyService.getCompanyById(id);
        model.addAttribute("companyDto", companyService.toDto(company));
        model.addAttribute("departments", AuthController.DEPARTMENTS);
        model.addAttribute("isEdit", true);
        return "admin/company-form";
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
            return "admin/company-form";
        }
        try {
            companyService.updateCompany(id, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Company drive updated successfully.");
            return "redirect:/admin/companies";
        } catch (BusinessRuleException ex) {
            dto.setId(id);
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("departments", AuthController.DEPARTMENTS);
            model.addAttribute("isEdit", true);
            return "admin/company-form";
        }
    }

    @PostMapping("/companies/delete/{id}")
    public String deleteCompany(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        companyService.deleteCompany(id);
        redirectAttributes.addFlashAttribute("successMessage", "Company drive deleted successfully.");
        return "redirect:/admin/companies";
    }

    // ==================== PLACEMENT OFFICER MANAGEMENT ====================

    @GetMapping("/officers")
    public String listOfficers(Model model) {
        if (!model.containsAttribute("officerRequest")) {
            model.addAttribute("officerRequest", new OfficerAccountRequest());
        }
        model.addAttribute("officers", userService.getAllPlacementOfficers());
        return "admin/officers";
    }

    @PostMapping("/officers")
    public String createOfficer(@Valid @ModelAttribute("officerRequest") OfficerAccountRequest request,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("officers", userService.getAllPlacementOfficers());
            return "admin/officers";
        }
        try {
            userService.createPlacementOfficer(request);
            redirectAttributes.addFlashAttribute("successMessage", "Placement Officer account created successfully.");
            return "redirect:/admin/officers";
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("officers", userService.getAllPlacementOfficers());
            return "admin/officers";
        }
    }

    @PostMapping("/officers/toggle/{id}")
    public String toggleOfficer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.toggleUserStatus(id);
        redirectAttributes.addFlashAttribute("successMessage", "Placement Officer status updated.");
        return "redirect:/admin/officers";
    }

    @PostMapping("/officers/delete/{id}")
    public String deleteOfficer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.deleteOfficer(id);
        redirectAttributes.addFlashAttribute("successMessage", "Placement Officer account removed.");
        return "redirect:/admin/officers";
    }

    // ==================== APPLICATIONS & PLACEMENT REPORTS ====================

    @GetMapping("/applications")
    public String listApplications(@RequestParam(required = false) Long companyId,
                                   @RequestParam(required = false) ApplicationStatus status,
                                   Model model) {
        model.addAttribute("applications", jobApplicationService.filterApplications(companyId, status));
        model.addAttribute("companies", companyService.getAllCompanies());
        model.addAttribute("statuses", ApplicationStatus.values());
        model.addAttribute("selectedCompanyId", companyId);
        model.addAttribute("selectedStatus", status);
        return "admin/applications";
    }

    @GetMapping("/reports")
    public String placementReports(Model model) {
        model.addAttribute("stats", dashboardService.getOverallStats());
        model.addAttribute("results", placementResultService.getAllPlacementResults());
        return "admin/reports";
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
