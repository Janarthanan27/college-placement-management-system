package com.college.placement.controller.api;

import com.college.placement.dto.ApiResponse;
import com.college.placement.dto.RegisterRequest;
import com.college.placement.dto.StudentProfileDto;
import com.college.placement.entity.Student;
import com.college.placement.security.CustomUserDetails;
import com.college.placement.service.StudentService;
import com.college.placement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    private final UserService userService;
    private final StudentService studentService;

    public AuthRestController(UserService userService, StudentService studentService) {
        this.userService = userService;
        this.studentService = studentService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<StudentProfileDto>> register(@Valid @RequestBody RegisterRequest request) {
        Student student = userService.registerStudent(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Student registered successfully", studentService.toDto(student)));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Map<String, Object>>> currentUser(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.ok("Authenticated user", Map.of(
                "id", userDetails.getId(),
                "fullName", userDetails.getFullName(),
                "email", userDetails.getUsername(),
                "role", userDetails.getRole().name()
        )));
    }
}
