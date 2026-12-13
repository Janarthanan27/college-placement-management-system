package com.college.placement.controller;

import com.college.placement.entity.Role;
import com.college.placement.entity.Student;
import com.college.placement.security.CustomUserDetails;
import com.college.placement.service.FileStorageService;
import com.college.placement.service.StudentService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class ResumeController {

    private final FileStorageService fileStorageService;
    private final StudentService studentService;

    public ResumeController(FileStorageService fileStorageService, StudentService studentService) {
        this.fileStorageService = fileStorageService;
        this.studentService = studentService;
    }

    @GetMapping("/files/resumes/{filename:.+}")
    public ResponseEntity<Resource> downloadResume(@PathVariable String filename,
                                                   @AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails.getRole() == Role.STUDENT) {
            Student student = studentService.getStudentByEmail(userDetails.getUsername());
            String expectedSuffix = "/files/resumes/" + filename;
            if (student.getResumeUrl() == null || !student.getResumeUrl().equals(expectedSuffix)) {
                throw new AccessDeniedException("You are only authorized to download your own resume.");
            }
        }

        Resource resource = fileStorageService.loadResume(filename);
        MediaType contentType = filename.toLowerCase().endsWith(".pdf")
                ? MediaType.APPLICATION_PDF
                : MediaType.APPLICATION_OCTET_STREAM;

        return ResponseEntity.ok()
                .contentType(contentType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(resource);
    }
}
