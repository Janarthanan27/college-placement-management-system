-- ============================================================================
-- College Placement Management System - Sample Data
-- Default password for all sample accounts: Password@123
-- (BCrypt hash generated with cost 10)
-- ============================================================================

USE college_placement_db;

INSERT INTO users (id, email, password, full_name, role, enabled, created_at) VALUES
(1, 'admin@college.edu', '$2a$10$.MZRHan3GKYYI9hWso8YruY.pxGbok6n3Niz4/gYodS5p0WIJPKlq', 'Dr. Rajesh Kumar', 'ADMIN', b'1', NOW()),
(2, 'officer@college.edu', '$2a$10$.MZRHan3GKYYI9hWso8YruY.pxGbok6n3Niz4/gYodS5p0WIJPKlq', 'Priya Sharma', 'PLACEMENT_OFFICER', b'1', NOW()),
(3, 'arjun.it@college.edu', '$2a$10$.MZRHan3GKYYI9hWso8YruY.pxGbok6n3Niz4/gYodS5p0WIJPKlq', 'Arjun Mehta', 'STUDENT', b'1', NOW()),
(4, 'sneha.cse@college.edu', '$2a$10$.MZRHan3GKYYI9hWso8YruY.pxGbok6n3Niz4/gYodS5p0WIJPKlq', 'Sneha Patel', 'STUDENT', b'1', NOW()),
(5, 'vikram.ece@college.edu', '$2a$10$.MZRHan3GKYYI9hWso8YruY.pxGbok6n3Niz4/gYodS5p0WIJPKlq', 'Vikram Nair', 'STUDENT', b'1', NOW()),
(6, 'ananya.it@college.edu', '$2a$10$.MZRHan3GKYYI9hWso8YruY.pxGbok6n3Niz4/gYodS5p0WIJPKlq', 'Ananya Verma', 'STUDENT', b'1', NOW())
ON DUPLICATE KEY UPDATE email = VALUES(email);

INSERT INTO students (id, user_id, full_name, email, phone_number, department, registration_number, graduation_year, cgpa, tenth_percentage, twelfth_percentage, current_backlogs, history_of_arrears, resume_url) VALUES
(1, 3, 'Arjun Mehta', 'arjun.it@college.edu', '9876543210', 'Information Technology', '2022IT001', 2026, 8.45, 91.20, 89.50, 0, b'0', 'https://example.com/resumes/arjun-mehta.pdf'),
(2, 4, 'Sneha Patel', 'sneha.cse@college.edu', '9876543211', 'Computer Science', '2022CS014', 2026, 8.90, 94.00, 92.40, 0, b'0', 'https://example.com/resumes/sneha-patel.pdf'),
(3, 5, 'Vikram Nair', 'vikram.ece@college.edu', '9876543212', 'Electronics and Communication', '2022EC021', 2026, 6.75, 82.00, 79.50, 1, b'1', NULL),
(4, 6, 'Ananya Verma', 'ananya.it@college.edu', '9876543213', 'Information Technology', '2022IT032', 2026, 7.60, 88.50, 86.00, 0, b'0', 'https://example.com/resumes/ananya-verma.pdf')
ON DUPLICATE KEY UPDATE registration_number = VALUES(registration_number);

INSERT INTO companies (id, company_name, job_role, job_description, package_ctc, application_deadline, drive_date, job_location, active, created_by, created_at) VALUES
(1, 'Infosys', 'Systems Engineer', 'Full-stack Java and cloud engineering role across enterprise digital platforms.', 6.50, DATE_ADD(CURDATE(), INTERVAL 15 DAY), DATE_ADD(CURDATE(), INTERVAL 22 DAY), 'Bengaluru', b'1', 2, NOW()),
(2, 'TCS Digital', 'Software Developer', 'Build scalable microservices using Spring Boot, Angular, and cloud-native tools.', 7.20, DATE_ADD(CURDATE(), INTERVAL 10 DAY), DATE_ADD(CURDATE(), INTERVAL 18 DAY), 'Chennai', b'1', 2, NOW()),
(3, 'Zoho Corporation', 'Member Technical Staff', 'Product development in Java, distributed systems, and high-throughput databases.', 8.50, DATE_ADD(CURDATE(), INTERVAL 20 DAY), DATE_ADD(CURDATE(), INTERVAL 28 DAY), 'Chennai', b'1', 2, NOW()),
(4, 'Cognizant', 'Programmer Analyst', 'Enterprise application development and QA automation.', 4.80, DATE_ADD(CURDATE(), INTERVAL 12 DAY), DATE_ADD(CURDATE(), INTERVAL 20 DAY), 'Hyderabad', b'1', 2, NOW())
ON DUPLICATE KEY UPDATE company_name = VALUES(company_name);

INSERT INTO company_eligibility (id, company_id, required_department, minimum_cgpa, max_allowed_backlogs, required_graduation_year, minimum_tenth_percentage, minimum_twelfth_percentage, allow_history_of_arrears) VALUES
(1, 1, 'Information Technology, Computer Science', 7.00, 0, 2026, 60.00, 60.00, b'1'),
(2, 2, 'Computer Science, Information Technology', 7.50, 0, 2026, 70.00, 70.00, b'0'),
(3, 3, 'ALL', 7.00, 0, 2026, 65.00, 65.00, b'1'),
(4, 4, 'Computer Science, Information Technology, Electronics and Communication', 6.00, 1, 2026, 60.00, 60.00, b'1')
ON DUPLICATE KEY UPDATE company_id = VALUES(company_id);

INSERT INTO job_applications (id, student_id, company_id, application_date, status, remarks, updated_at) VALUES
(1, 1, 1, NOW(), 'SELECTED', 'Cleared Technical & HR rounds with strong Java fundamentals.', NOW()),
(2, 2, 2, NOW(), 'TECHNICAL_INTERVIEW', 'Shortlisted after clearing TCS Digital aptitude assessment.', NOW()),
(3, 4, 1, NOW(), 'SHORTLISTED', 'Resume and academic profile shortlisted.', NOW()),
(4, 3, 4, NOW(), 'APPLIED', 'Application submitted for Cognizant drive.', NOW())
ON DUPLICATE KEY UPDATE status = VALUES(status);

INSERT INTO placement_results (id, application_id, student_id, company_id, offered_ctc, job_role, selection_date, remarks) VALUES
(1, 1, 1, 1, 6.50, 'Systems Engineer', CURDATE(), 'Offer letter issued during campus drive.')
ON DUPLICATE KEY UPDATE application_id = VALUES(application_id);
