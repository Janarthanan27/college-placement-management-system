package com.college.placement.controller;

import com.college.placement.dto.EligibilityResultDto;
import com.college.placement.dto.JobApplicationDto;
import com.college.placement.dto.StudentProfileDto;
import com.college.placement.entity.Company;
import com.college.placement.entity.PlacementResult;
import com.college.placement.entity.Student;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final StudentService studentService;
    private final CompanyService companyService;
    private final EligibilityService eligibilityService;
    private final JobApplicationService jobApplicationService;
    private final PlacementResultService placementResultService;
    private final FileStorageService fileStorageService;
    private final CsvExportService csvExportService;

    public StudentController(StudentService studentService,
                             CompanyService companyService,
                             EligibilityService eligibilityService,
                             JobApplicationService jobApplicationService,
                             PlacementResultService placementResultService,
                             FileStorageService fileStorageService,
                             CsvExportService csvExportService) {
        this.studentService = studentService;
        this.companyService = companyService;
        this.eligibilityService = eligibilityService;
        this.jobApplicationService = jobApplicationService;
        this.placementResultService = placementResultService;
        this.fileStorageService = fileStorageService;
        this.csvExportService = csvExportService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        Student student = studentService.getStudentByEmail(userDetails.getUsername());
        List<Company> upcomingDrives = companyService.getUpcomingDrives();
        List<EligibilityResultDto> evaluations = eligibilityService.evaluateAllCompaniesForStudent(student, upcomingDrives);
        long eligibleCount = evaluations.stream().filter(EligibilityResultDto::isEligible).count();
        List<JobApplicationDto> applications = jobApplicationService.getApplicationsByStudent(student.getId());
        List<PlacementResult> offers = placementResultService.getPlacementResultsForStudent(student.getId());

        model.addAttribute("student", student);
        model.addAttribute("profileCompletion", student.getProfileCompletionPercentage());
        model.addAttribute("upcomingDrives", upcomingDrives);
        model.addAttribute("eligibleCount", eligibleCount);
        model.addAttribute("appliedCount", applications.size());
        model.addAttribute("offersCount", offers.size());
        model.addAttribute("recentApplications", applications.stream().limit(5).toList());
        return "student/dashboard";
    }

    @GetMapping("/profile")
    public String profilePage(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        Student student = studentService.getStudentByEmail(userDetails.getUsername());
        model.addAttribute("studentDto", studentService.toDto(student));
        model.addAttribute("departments", AuthController.DEPARTMENTS);
        return "student/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal CustomUserDetails userDetails,
                                @Valid @ModelAttribute("studentDto") StudentProfileDto dto,
                                BindingResult bindingResult,
                                @RequestParam(value = "resumeFile", required = false) MultipartFile resumeFile,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        Student student = studentService.getStudentByEmail(userDetails.getUsername());
        if (bindingResult.hasErrors()) {
            dto.setId(student.getId());
            dto.setProfileCompletionPercentage(student.getProfileCompletionPercentage());
            model.addAttribute("departments", AuthController.DEPARTMENTS);
            return "student/profile";
        }
        try {
            dto.setEmail(student.getEmail());
            if (resumeFile != null && !resumeFile.isEmpty()) {
                String uploadedPath = fileStorageService.storeResume(resumeFile, student.getId());
                dto.setResumeUrl(uploadedPath);
            }
            studentService.updateStudentProfile(student.getId(), dto);
            redirectAttributes.addFlashAttribute("successMessage", "Profile and academic details updated successfully.");
            return "redirect:/student/profile";
        } catch (BusinessRuleException ex) {
            dto.setId(student.getId());
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("departments", AuthController.DEPARTMENTS);
            return "student/profile";
        }
    }

    @GetMapping("/companies")
    public String companyDrives(@AuthenticationPrincipal CustomUserDetails userDetails,
                                @RequestParam(required = false) String keyword,
                                @RequestParam(required = false) String department,
                                @RequestParam(required = false, defaultValue = "false") boolean eligibleOnly,
                                Model model) {
        Student student = studentService.getStudentByEmail(userDetails.getUsername());
        List<Company> companies = companyService.searchCompanies(keyword, department);

        Map<Company, EligibilityResultDto> driveMap = new LinkedHashMap<>();
        for (Company company : companies) {
            EligibilityResultDto result = eligibilityService.evaluateEligibility(student, company);
            if (!eligibleOnly || result.isEligible()) {
                driveMap.put(company, result);
            }
        }

        model.addAttribute("student", student);
        model.addAttribute("driveMap", driveMap);
        model.addAttribute("keyword", keyword);
        model.addAttribute("department", department);
        model.addAttribute("eligibleOnly", eligibleOnly);
        model.addAttribute("departments", AuthController.DEPARTMENTS);
        return "student/companies";
    }

    @PostMapping("/companies/{id}/apply")
    public String applyForDrive(@PathVariable Long id,
                                @AuthenticationPrincipal CustomUserDetails userDetails,
                                RedirectAttributes redirectAttributes) {
        Student student = studentService.getStudentByEmail(userDetails.getUsername());
        try {
            jobApplicationService.applyForCompany(student.getId(), id);
            redirectAttributes.addFlashAttribute("successMessage", "Application submitted successfully!");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/student/companies";
    }

    @GetMapping("/applications")
    public String myApplications(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        Student student = studentService.getStudentByEmail(userDetails.getUsername());
        model.addAttribute("applications", jobApplicationService.getApplicationsByStudent(student.getId()));
        return "student/applications";
    }

    @GetMapping("/history")
    public String placementHistory(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        Student student = studentService.getStudentByEmail(userDetails.getUsername());
        model.addAttribute("student", student);
        model.addAttribute("results", placementResultService.getPlacementResultsForStudent(student.getId()));
        model.addAttribute("applications", jobApplicationService.getApplicationsByStudent(student.getId()));
        return "student/history";
    }

    @GetMapping("/history/export/csv")
    public ResponseEntity<byte[]> exportStudentReport(@AuthenticationPrincipal CustomUserDetails userDetails) {
        Student student = studentService.getStudentByEmail(userDetails.getUsername());
        List<JobApplicationDto> apps = jobApplicationService.getApplicationsByStudent(student.getId());
        List<PlacementResult> results = placementResultService.getPlacementResultsForStudent(student.getId());

        byte[] csvBytes = csvExportService.exportStudentPlacementReportCsv(student, apps, results);
        String fileName = "placement-report-" + student.getRegistrationNumber() + ".csv";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName)
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvBytes);
    }
}
