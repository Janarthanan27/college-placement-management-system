package com.college.placement.service;

import com.college.placement.dto.RegisterRequest;
import com.college.placement.entity.Role;
import com.college.placement.entity.Student;
import com.college.placement.entity.User;
import com.college.placement.exception.BusinessRuleException;
import com.college.placement.repository.StudentRepository;
import com.college.placement.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private RegisterRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new RegisterRequest();
        validRequest.setFullName("Karthik Raja");
        validRequest.setEmail("karthik@college.edu");
        validRequest.setPassword("Secret@123");
        validRequest.setConfirmPassword("Secret@123");
        validRequest.setRegistrationNumber("2022IT099");
        validRequest.setDepartment("Information Technology");
        validRequest.setGraduationYear(2026);
        validRequest.setCgpa(new BigDecimal("8.10"));
    }

    @Test
    void shouldRegisterStudentWithEncodedPassword() {
        when(userRepository.existsByEmailIgnoreCase("karthik@college.edu")).thenReturn(false);
        when(studentRepository.existsByEmailIgnoreCase("karthik@college.edu")).thenReturn(false);
        when(studentRepository.existsByRegistrationNumberIgnoreCase("2022IT099")).thenReturn(false);
        when(passwordEncoder.encode("Secret@123")).thenReturn("$2a$10$encodedHash");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        Student saved = userService.registerStudent(validRequest);
        assertThat(saved.getUser().getRole()).isEqualTo(Role.STUDENT);
        assertThat(saved.getUser().getPassword()).isEqualTo("$2a$10$encodedHash");
        assertThat(saved.getRegistrationNumber()).isEqualTo("2022IT099");
    }

    @Test
    void shouldRejectMismatchedPasswords() {
        validRequest.setConfirmPassword("Different@123");
        assertThatThrownBy(() -> userService.registerStudent(validRequest))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("do not match");
    }

    @Test
    void shouldRejectDuplicateEmail() {
        when(userRepository.existsByEmailIgnoreCase("karthik@college.edu")).thenReturn(true);
        assertThatThrownBy(() -> userService.registerStudent(validRequest))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("already exists");
    }
}
