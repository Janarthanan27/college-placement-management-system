package com.college.placement.config;

import com.college.placement.entity.*;
import com.college.placement.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final PlacementResultRepository placementResultRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           StudentRepository studentRepository,
                           CompanyRepository companyRepository,
                           JobApplicationRepository jobApplicationRepository,
                           PlacementResultRepository placementResultRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.jobApplicationRepository = jobApplicationRepository;
        this.placementResultRepository = placementResultRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        String encodedDefaultPass = passwordEncoder.encode("Password@123");

        User admin = createUser("Dr. Rajesh Kumar", "admin@college.edu", encodedDefaultPass, Role.ADMIN);
        User officer = createUser("Priya Sharma", "officer@college.edu", encodedDefaultPass, Role.PLACEMENT_OFFICER);

        Student arjun = createStudent("Arjun Mehta", "arjun.it@college.edu", encodedDefaultPass,
                "9876543210", "Information Technology", "2022IT001", 2026,
                new BigDecimal("8.45"), new BigDecimal("91.20"), new BigDecimal("89.50"),
                0, false, "https://example.com/resumes/arjun-mehta.pdf");

        Student sneha = createStudent("Sneha Patel", "sneha.cse@college.edu", encodedDefaultPass,
                "9876543211", "Computer Science", "2022CS014", 2026,
                new BigDecimal("8.90"), new BigDecimal("94.00"), new BigDecimal("92.40"),
                0, false, "https://example.com/resumes/sneha-patel.pdf");

        Student vikram = createStudent("Vikram Nair", "vikram.ece@college.edu", encodedDefaultPass,
                "9876543212", "Electronics and Communication", "2022EC021", 2026,
                new BigDecimal("6.75"), new BigDecimal("82.00"), new BigDecimal("79.50"),
                1, true, null);

        Student ananya = createStudent("Ananya Verma", "ananya.it@college.edu", encodedDefaultPass,
                "9876543213", "Information Technology", "2022IT032", 2026,
                new BigDecimal("7.60"), new BigDecimal("88.50"), new BigDecimal("86.00"),
                0, false, "https://example.com/resumes/ananya-verma.pdf");

        Company infosys = createCompany("Infosys", "Systems Engineer",
                "Full-stack Java and cloud engineering role across enterprise digital platforms.",
                new BigDecimal("6.50"), LocalDate.now().plusDays(15), LocalDate.now().plusDays(22),
                "Bengaluru", officer,
                "Information Technology, Computer Science", new BigDecimal("7.00"), 0, 2026,
                new BigDecimal("60.00"), new BigDecimal("60.00"), true);

        Company tcs = createCompany("TCS Digital", "Software Developer",
                "Build scalable microservices using Spring Boot, Angular, and cloud-native tools.",
                new BigDecimal("7.20"), LocalDate.now().plusDays(10), LocalDate.now().plusDays(18),
                "Chennai", officer,
                "Computer Science, Information Technology", new BigDecimal("7.50"), 0, 2026,
                new BigDecimal("70.00"), new BigDecimal("70.00"), false);

        Company zoho = createCompany("Zoho Corporation", "Member Technical Staff",
                "Product development in Java, distributed systems, and high-throughput databases.",
                new BigDecimal("8.50"), LocalDate.now().plusDays(20), LocalDate.now().plusDays(28),
                "Chennai", officer,
                "ALL", new BigDecimal("7.00"), 0, 2026,
                new BigDecimal("65.00"), new BigDecimal("65.00"), true);

        Company cognizant = createCompany("Cognizant", "Programmer Analyst",
                "Enterprise application development and QA automation.",
                new BigDecimal("4.80"), LocalDate.now().plusDays(12), LocalDate.now().plusDays(20),
                "Hyderabad", officer,
                "Computer Science, Information Technology, Electronics and Communication", new BigDecimal("6.00"), 1, 2026,
                new BigDecimal("60.00"), new BigDecimal("60.00"), true);

        JobApplication app1 = createApplication(arjun, infosys, ApplicationStatus.SELECTED,
                "Cleared Technical & HR rounds with strong Java fundamentals.");
        createApplication(sneha, tcs, ApplicationStatus.TECHNICAL_INTERVIEW,
                "Shortlisted after clearing TCS Digital aptitude assessment.");
        createApplication(ananya, infosys, ApplicationStatus.SHORTLISTED,
                "Resume and academic profile shortlisted.");
        createApplication(vikram, cognizant, ApplicationStatus.APPLIED,
                "Application submitted for Cognizant drive.");

        PlacementResult result = new PlacementResult();
        result.setApplication(app1);
        result.setStudent(arjun);
        result.setCompany(infosys);
        result.setOfferedCtc(infosys.getPackageCtc());
        result.setJobRole(infosys.getJobRole());
        result.setSelectionDate(LocalDate.now());
        result.setRemarks("Offer letter issued during campus drive.");
        placementResultRepository.save(result);
    }

    private User createUser(String fullName, String email, String encodedPass, Role role) {
        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(encodedPass);
        user.setRole(role);
        user.setEnabled(true);
        return userRepository.save(user);
    }

    private Student createStudent(String fullName, String email, String encodedPass,
                                  String phone, String dept, String regNo, int gradYear,
                                  BigDecimal cgpa, BigDecimal tenth, BigDecimal twelfth,
                                  int backlogs, boolean historyOfArrears, String resumeUrl) {
        User user = createUser(fullName, email, encodedPass, Role.STUDENT);
        Student student = new Student();
        student.setUser(user);
        student.setFullName(fullName);
        student.setEmail(email);
        student.setPhoneNumber(phone);
        student.setDepartment(dept);
        student.setRegistrationNumber(regNo);
        student.setGraduationYear(gradYear);
        student.setCgpa(cgpa);
        student.setTenthPercentage(tenth);
        student.setTwelfthPercentage(twelfth);
        student.setCurrentBacklogs(backlogs);
        student.setHistoryOfArrears(historyOfArrears);
        student.setResumeUrl(resumeUrl);
        return studentRepository.save(student);
    }

    private Company createCompany(String name, String role, String desc, BigDecimal ctc,
                                  LocalDate deadline, LocalDate driveDate, String location, User createdBy,
                                  String reqDept, BigDecimal minCgpa, int maxBacklogs, int reqGradYear,
                                  BigDecimal min10th, BigDecimal min12th, boolean allowArrears) {
        Company company = new Company();
        company.setCompanyName(name);
        company.setJobRole(role);
        company.setJobDescription(desc);
        company.setPackageCtc(ctc);
        company.setApplicationDeadline(deadline);
        company.setDriveDate(driveDate);
        company.setJobLocation(location);
        company.setActive(true);
        company.setCreatedBy(createdBy);

        CompanyEligibility eligibility = new CompanyEligibility();
        eligibility.setRequiredDepartment(reqDept);
        eligibility.setMinimumCgpa(minCgpa);
        eligibility.setMaxAllowedBacklogs(maxBacklogs);
        eligibility.setRequiredGraduationYear(reqGradYear);
        eligibility.setMinimumTenthPercentage(min10th);
        eligibility.setMinimumTwelfthPercentage(min12th);
        eligibility.setAllowHistoryOfArrears(allowArrears);
        company.setEligibility(eligibility);

        return companyRepository.save(company);
    }

    private JobApplication createApplication(Student student, Company company, ApplicationStatus status, String remarks) {
        JobApplication app = new JobApplication();
        app.setStudent(student);
        app.setCompany(company);
        app.setApplicationDate(LocalDateTime.now());
        app.setStatus(status);
        app.setRemarks(remarks);
        return jobApplicationRepository.save(app);
    }
}
