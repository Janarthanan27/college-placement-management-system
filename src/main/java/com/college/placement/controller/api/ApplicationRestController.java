package com.college.placement.controller.api;

import com.college.placement.dto.ApiResponse;
import com.college.placement.dto.JobApplicationDto;
import com.college.placement.entity.ApplicationStatus;
import com.college.placement.entity.JobApplication;
import com.college.placement.entity.Student;
import com.college.placement.security.CustomUserDetails;
import com.college.placement.service.JobApplicationService;
import com.college.placement.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationRestController {

    private final JobApplicationService jobApplicationService;
    private final StudentService studentService;

    public ApplicationRestController(JobApplicationService jobApplicationService,
                                     StudentService studentService) {
        this.jobApplicationService = jobApplicationService;
        this.studentService = studentService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<ApiResponse<List<JobApplicationDto>>> listApplications(
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) ApplicationStatus status) {
        return ResponseEntity.ok(ApiResponse.ok("Applications fetched",
                jobApplicationService.filterApplications(companyId, status)));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<List<JobApplicationDto>>> myApplications(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        Student student = studentService.getStudentByEmail(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.ok("Your applications fetched",
                jobApplicationService.getApplicationsByStudent(student.getId())));
    }

    @PostMapping("/apply/{companyId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<JobApplicationDto>> apply(
            @PathVariable Long companyId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        Student student = studentService.getStudentByEmail(userDetails.getUsername());
        JobApplication application = jobApplicationService.applyForCompany(student.getId(), companyId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Application submitted successfully", jobApplicationService.toDto(application)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<ApiResponse<JobApplicationDto>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody JobApplicationDto.StatusUpdateRequest request) {
        JobApplication updated = jobApplicationService.updateApplicationStatus(id, request.getStatus(), request.getRemarks());
        return ResponseEntity.ok(ApiResponse.ok("Application status updated", jobApplicationService.toDto(updated)));
    }
}
