package com.college.placement.controller.api;

import com.college.placement.dto.ApiResponse;
import com.college.placement.dto.EligibilityResultDto;
import com.college.placement.entity.Company;
import com.college.placement.entity.Role;
import com.college.placement.entity.Student;
import com.college.placement.security.CustomUserDetails;
import com.college.placement.service.CompanyService;
import com.college.placement.service.EligibilityService;
import com.college.placement.service.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/eligibility")
public class EligibilityRestController {

    private final EligibilityService eligibilityService;
    private final StudentService studentService;
    private final CompanyService companyService;

    public EligibilityRestController(EligibilityService eligibilityService,
                                     StudentService studentService,
                                     CompanyService companyService) {
        this.eligibilityService = eligibilityService;
        this.studentService = studentService;
        this.companyService = companyService;
    }

    @GetMapping("/check")
    public ResponseEntity<ApiResponse<EligibilityResultDto>> checkEligibility(
            @RequestParam Long studentId,
            @RequestParam Long companyId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        Student student = studentService.getStudentById(studentId);
        if (userDetails.getRole() == Role.STUDENT && !student.getEmail().equalsIgnoreCase(userDetails.getUsername())) {
            throw new AccessDeniedException("Students can only check their own eligibility.");
        }
        Company company = companyService.getCompanyById(companyId);
        EligibilityResultDto result = eligibilityService.evaluateEligibility(student, company);
        return ResponseEntity.ok(ApiResponse.ok("Eligibility evaluated", result));
    }

    @GetMapping("/company/{companyId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<ApiResponse<List<EligibilityResultDto>>> companyEligibilityList(@PathVariable Long companyId) {
        Company company = companyService.getCompanyById(companyId);
        List<Student> students = studentService.getAllStudents();
        List<EligibilityResultDto> results = eligibilityService.evaluateAllStudentsForCompany(students, company);
        return ResponseEntity.ok(ApiResponse.ok("Company eligibility list computed", results));
    }

    @GetMapping("/my-drives")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<List<EligibilityResultDto>>> myDriveEligibility(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        Student student = studentService.getStudentByEmail(userDetails.getUsername());
        List<Company> companies = companyService.getAllCompanies();
        List<EligibilityResultDto> results = eligibilityService.evaluateAllCompaniesForStudent(student, companies);
        return ResponseEntity.ok(ApiResponse.ok("Eligibility evaluated for all drives", results));
    }
}
