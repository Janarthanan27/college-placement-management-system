package com.college.placement;

import com.college.placement.dto.CompanyDto;
import com.college.placement.dto.RegisterRequest;
import com.college.placement.entity.Role;
import com.college.placement.entity.User;
import com.college.placement.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class IntegrationFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setupUsers() {
        if (userRepository.findByEmailIgnoreCase("admin.test@college.edu").isEmpty()) {
            User admin = new User();
            admin.setFullName("Test Admin");
            admin.setEmail("admin.test@college.edu");
            admin.setPassword(passwordEncoder.encode("Password@123"));
            admin.setRole(Role.ADMIN);
            admin.setEnabled(true);
            userRepository.save(admin);
        }
    }

    @Test
    void loginAndRegisterPagesShouldLoadPublicly() throws Exception {
        mockMvc.perform(get("/login")).andExpect(status().isOk());
        mockMvc.perform(get("/register")).andExpect(status().isOk());
    }

    @Test
    void unauthenticatedUserShouldRedirectToLogin() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(username = "student@college.edu", roles = {"STUDENT"})
    void studentShouldBeForbiddenFromAdminAndOfficerRoutes() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/officer/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "officer@college.edu", roles = {"PLACEMENT_OFFICER"})
    void officerShouldBeForbiddenFromAdminRoutes() throws Exception {
        mockMvc.perform(get("/admin/officers"))
                .andExpect(status().isForbidden());
    }

    @Test
    void fullStudentRegistrationAndCompanyApplicationFlowShouldWork() throws Exception {
        // 1. Register student via REST API
        RegisterRequest reg = new RegisterRequest();
        reg.setFullName("Meera Krishnan");
        reg.setEmail("meera@college.edu");
        reg.setPassword("Password@123");
        reg.setConfirmPassword("Password@123");
        reg.setRegistrationNumber("2022IT108");
        reg.setDepartment("Information Technology");
        reg.setGraduationYear(2026);
        reg.setCgpa(new BigDecimal("8.75"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true));

        // 2. Admin creates a company via REST API
        CompanyDto companyDto = new CompanyDto();
        companyDto.setCompanyName("TechCorp");
        companyDto.setJobRole("Java Developer");
        companyDto.setJobDescription("Spring Boot & Microservices");
        companyDto.setPackageCtc(new BigDecimal("7.50"));
        companyDto.setApplicationDeadline(LocalDate.now().plusDays(10));
        companyDto.setDriveDate(LocalDate.now().plusDays(15));
        companyDto.setJobLocation("Bengaluru");
        companyDto.setActive(true);
        companyDto.setRequiredDepartment("Information Technology");
        companyDto.setMinimumCgpa(new BigDecimal("7.00"));
        companyDto.setMaxAllowedBacklogs(0);
        companyDto.setRequiredGraduationYear(2026);

        String companyResponse = mockMvc.perform(post("/api/companies")
                        .with(httpBasic("admin.test@college.edu", "Password@123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(companyDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.companyName").value("TechCorp"))
                .andReturn().getResponse().getContentAsString();

        Long companyId = objectMapper.readTree(companyResponse).path("data").path("id").asLong();

        // 3. Registered student checks eligibility and applies
        mockMvc.perform(get("/api/eligibility/my-drives")
                        .with(httpBasic("meera@college.edu", "Password@123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].eligible").value(true));

        mockMvc.perform(post("/api/applications/apply/" + companyId)
                        .with(httpBasic("meera@college.edu", "Password@123")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("APPLIED"));

        // 4. Duplicate application must be rejected
        mockMvc.perform(post("/api/applications/apply/" + companyId)
                        .with(httpBasic("meera@college.edu", "Password@123")))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("already applied")));

        // 5. Admin signs in via form login and accesses dashboard MVC view
        MvcResult loginResult = mockMvc.perform(formLogin("/login")
                        .user("email", "admin.test@college.edu")
                        .password("Password@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"))
                .andReturn();

        MockHttpSession adminSession = (MockHttpSession) loginResult.getRequest().getSession(false);
        mockMvc.perform(get("/admin/dashboard").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Admin Dashboard")));

        // 6. Registered student signs in via form login and views student dashboard & drives
        MvcResult studentLogin = mockMvc.perform(formLogin("/login")
                        .user("email", "meera@college.edu")
                        .password("Password@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/dashboard"))
                .andReturn();

        MockHttpSession studentSession = (MockHttpSession) studentLogin.getRequest().getSession(false);
        mockMvc.perform(get("/student/dashboard").session(studentSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Student Dashboard")));
        mockMvc.perform(get("/student/companies").session(studentSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("TechCorp")));
    }
}
