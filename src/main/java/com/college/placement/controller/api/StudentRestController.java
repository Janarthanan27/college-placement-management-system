package com.college.placement.controller.api;

import com.college.placement.dto.ApiResponse;
import com.college.placement.dto.StudentProfileDto;
import com.college.placement.entity.Role;
import com.college.placement.entity.Student;
import com.college.placement.security.CustomUserDetails;
import com.college.placement.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentRestController {

    private final StudentService studentService;

    public StudentRestController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<ApiResponse<List<StudentProfileDto>>> getStudents(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String department) {
        List<StudentProfileDto> list = studentService.searchStudents(keyword, department)
                .stream()
                .map(studentService::toDto)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok("Students fetched successfully", list));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentProfileDto>> getStudentById(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        Student student = studentService.getStudentById(id);
        if (userDetails.getRole() == Role.STUDENT && !student.getEmail().equalsIgnoreCase(userDetails.getUsername())) {
            throw new AccessDeniedException("Students can only view their own profile.");
        }
        return ResponseEntity.ok(ApiResponse.ok("Student fetched", studentService.toDto(student)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<StudentProfileDto>> createStudent(@Valid @RequestBody StudentProfileDto dto) {
        Student created = studentService.createStudentByAdmin(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Student created successfully", studentService.toDto(created)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentProfileDto>> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentProfileDto dto,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        Student existing = studentService.getStudentById(id);
        if (userDetails.getRole() == Role.PLACEMENT_OFFICER) {
            throw new AccessDeniedException("Placement officers cannot modify student records.");
        }
        if (userDetails.getRole() == Role.STUDENT && !existing.getEmail().equalsIgnoreCase(userDetails.getUsername())) {
            throw new AccessDeniedException("Students can only update their own profile.");
        }
        Student updated = studentService.updateStudentProfile(id, dto);
        return ResponseEntity.ok(ApiResponse.ok("Student profile updated", studentService.toDto(updated)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.ok(ApiResponse.ok("Student deleted successfully", null));
    }
}
