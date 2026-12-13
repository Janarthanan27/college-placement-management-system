package com.college.placement.service;

import com.college.placement.dto.StudentProfileDto;
import com.college.placement.entity.Role;
import com.college.placement.entity.Student;
import com.college.placement.entity.User;
import com.college.placement.exception.BusinessRuleException;
import com.college.placement.exception.ResourceNotFoundException;
import com.college.placement.repository.StudentRepository;
import com.college.placement.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(StudentRepository studentRepository,
                          UserRepository userRepository,
                          PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Student> searchStudents(String keyword, String department) {
        String cleanKeyword = keyword == null ? null : keyword.trim();
        String cleanDept = department == null ? null : department.trim();
        return studentRepository.searchStudents(cleanKeyword, cleanDept);
    }

    @Transactional(readOnly = true)
    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public Student getStudentByEmail(String email) {
        return studentRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for email: " + email));
    }

    public Student createStudentByAdmin(StudentProfileDto dto) {
        String normalizedEmail = dto.getEmail().trim().toLowerCase();
        String normalizedRegNo = dto.getRegistrationNumber().trim().toUpperCase();

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail) || studentRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BusinessRuleException("Email '" + normalizedEmail + "' is already in use.");
        }
        if (studentRepository.existsByRegistrationNumberIgnoreCase(normalizedRegNo)) {
            throw new BusinessRuleException("Registration number '" + normalizedRegNo + "' already exists.");
        }

        String rawPassword = (dto.getPassword() != null && !dto.getPassword().isBlank())
                ? dto.getPassword()
                : "Student@123";

        User user = new User();
        user.setFullName(dto.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(Role.STUDENT);
        user.setEnabled(true);
        User savedUser = userRepository.save(user);

        Student student = new Student();
        student.setUser(savedUser);
        student.setEmail(normalizedEmail);
        applyProfileFields(student, dto);
        return studentRepository.save(student);
    }

    public Student updateStudentProfile(Long studentId, StudentProfileDto dto) {
        Student student = getStudentById(studentId);
        String normalizedRegNo = dto.getRegistrationNumber().trim().toUpperCase();

        studentRepository.findByRegistrationNumberIgnoreCase(normalizedRegNo)
                .filter(existing -> !existing.getId().equals(studentId))
                .ifPresent(existing -> {
                    throw new BusinessRuleException("Registration number '" + normalizedRegNo + "' belongs to another student.");
                });

        if (dto.getEmail() != null && !dto.getEmail().trim().equalsIgnoreCase(student.getEmail())) {
            String newEmail = dto.getEmail().trim().toLowerCase();
            if (userRepository.existsByEmailIgnoreCase(newEmail)) {
                throw new BusinessRuleException("Email '" + newEmail + "' is already registered.");
            }
            student.setEmail(newEmail);
            if (student.getUser() != null) {
                student.getUser().setEmail(newEmail);
            }
        }

        applyProfileFields(student, dto);
        if (student.getUser() != null) {
            student.getUser().setFullName(student.getFullName());
        }
        return studentRepository.save(student);
    }

    public void updateResumeUrl(Long studentId, String resumeUrl) {
        Student student = getStudentById(studentId);
        student.setResumeUrl(resumeUrl);
        studentRepository.save(student);
    }

    public void deleteStudent(Long studentId) {
        Student student = getStudentById(studentId);
        User user = student.getUser();
        studentRepository.delete(student);
        if (user != null) {
            userRepository.delete(user);
        }
    }

    public StudentProfileDto toDto(Student student) {
        StudentProfileDto dto = new StudentProfileDto();
        dto.setId(student.getId());
        dto.setFullName(student.getFullName());
        dto.setEmail(student.getEmail());
        dto.setPhoneNumber(student.getPhoneNumber());
        dto.setDepartment(student.getDepartment());
        dto.setRegistrationNumber(student.getRegistrationNumber());
        dto.setGraduationYear(student.getGraduationYear());
        dto.setCgpa(student.getCgpa());
        dto.setTenthPercentage(student.getTenthPercentage());
        dto.setTwelfthPercentage(student.getTwelfthPercentage());
        dto.setCurrentBacklogs(student.getCurrentBacklogs());
        dto.setHistoryOfArrears(student.getHistoryOfArrears());
        dto.setResumeUrl(student.getResumeUrl());
        dto.setProfileCompletionPercentage(student.getProfileCompletionPercentage());
        return dto;
    }

    private void applyProfileFields(Student student, StudentProfileDto dto) {
        student.setFullName(dto.getFullName().trim());
        student.setPhoneNumber(dto.getPhoneNumber() != null ? dto.getPhoneNumber().trim() : null);
        student.setDepartment(dto.getDepartment().trim());
        student.setRegistrationNumber(dto.getRegistrationNumber().trim().toUpperCase());
        student.setGraduationYear(dto.getGraduationYear());
        student.setCgpa(dto.getCgpa());
        student.setTenthPercentage(dto.getTenthPercentage());
        student.setTwelfthPercentage(dto.getTwelfthPercentage());
        student.setCurrentBacklogs(dto.getCurrentBacklogs() != null ? dto.getCurrentBacklogs() : 0);
        student.setHistoryOfArrears(dto.getHistoryOfArrears() != null && dto.getHistoryOfArrears());
        if (dto.getResumeUrl() != null && !dto.getResumeUrl().isBlank()) {
            student.setResumeUrl(dto.getResumeUrl().trim());
        }
    }
}
