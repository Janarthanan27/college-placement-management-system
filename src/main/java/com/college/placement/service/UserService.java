package com.college.placement.service;

import com.college.placement.dto.OfficerAccountRequest;
import com.college.placement.dto.RegisterRequest;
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
public class UserService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       StudentRepository studentRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Student registerStudent(RegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BusinessRuleException("Password and Confirm Password do not match.");
        }
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        String normalizedRegNo = request.getRegistrationNumber().trim().toUpperCase();

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail) || studentRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BusinessRuleException("An account with email '" + normalizedEmail + "' already exists.");
        }
        if (studentRepository.existsByRegistrationNumberIgnoreCase(normalizedRegNo)) {
            throw new BusinessRuleException("Registration number '" + normalizedRegNo + "' is already registered.");
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.STUDENT);
        user.setEnabled(true);
        User savedUser = userRepository.save(user);

        Student student = new Student();
        student.setUser(savedUser);
        student.setFullName(request.getFullName().trim());
        student.setEmail(normalizedEmail);
        student.setRegistrationNumber(normalizedRegNo);
        student.setDepartment(request.getDepartment().trim());
        student.setGraduationYear(request.getGraduationYear());
        student.setPhoneNumber(request.getPhoneNumber() != null ? request.getPhoneNumber().trim() : null);
        student.setCgpa(request.getCgpa());
        student.setCurrentBacklogs(0);
        student.setHistoryOfArrears(false);

        return studentRepository.save(student);
    }

    public User createPlacementOfficer(OfficerAccountRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BusinessRuleException("An account with email '" + normalizedEmail + "' already exists.");
        }
        User officer = new User();
        officer.setFullName(request.getFullName().trim());
        officer.setEmail(normalizedEmail);
        officer.setPassword(passwordEncoder.encode(request.getPassword()));
        officer.setRole(Role.PLACEMENT_OFFICER);
        officer.setEnabled(true);
        return userRepository.save(officer);
    }

    @Transactional(readOnly = true)
    public List<User> getAllPlacementOfficers() {
        return userRepository.findByRoleOrderByCreatedAtDesc(Role.PLACEMENT_OFFICER);
    }

    public void toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        if (user.getRole() == Role.ADMIN) {
            throw new BusinessRuleException("Administrator account status cannot be disabled here.");
        }
        user.setEnabled(!user.isEnabled());
        userRepository.save(user);
    }

    public void deleteOfficer(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Placement officer not found with ID: " + userId));
        if (user.getRole() != Role.PLACEMENT_OFFICER) {
            throw new BusinessRuleException("Only Placement Officer accounts can be removed from this section.");
        }
        userRepository.delete(user);
    }

    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found for email: " + email));
    }
}
