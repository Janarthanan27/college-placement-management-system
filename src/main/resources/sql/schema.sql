-- ============================================================================
-- College Placement Management System - MySQL Schema
-- ============================================================================

CREATE DATABASE IF NOT EXISTS college_placement_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE college_placement_db;

-- 1. Users Table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(150) NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    role VARCHAR(30) NOT NULL,
    enabled BIT(1) NOT NULL DEFAULT b'1',
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email)
) ENGINE=InnoDB;

-- 2. Students Table
CREATE TABLE IF NOT EXISTS students (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    phone_number VARCHAR(20) NULL,
    department VARCHAR(100) NULL,
    registration_number VARCHAR(50) NULL,
    graduation_year INT NULL,
    cgpa DECIMAL(4,2) NULL,
    tenth_percentage DECIMAL(5,2) NULL,
    twelfth_percentage DECIMAL(5,2) NULL,
    current_backlogs INT NOT NULL DEFAULT 0,
    history_of_arrears BIT(1) NOT NULL DEFAULT b'0',
    resume_url VARCHAR(500) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_students_user UNIQUE (user_id),
    CONSTRAINT uk_students_email UNIQUE (email),
    CONSTRAINT uk_students_reg_no UNIQUE (registration_number),
    CONSTRAINT fk_students_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 3. Companies Table
CREATE TABLE IF NOT EXISTS companies (
    id BIGINT NOT NULL AUTO_INCREMENT,
    company_name VARCHAR(150) NOT NULL,
    job_role VARCHAR(150) NOT NULL,
    job_description TEXT NULL,
    package_ctc DECIMAL(10,2) NOT NULL,
    application_deadline DATE NOT NULL,
    drive_date DATE NOT NULL,
    job_location VARCHAR(150) NOT NULL,
    active BIT(1) NOT NULL DEFAULT b'1',
    created_by BIGINT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_companies_created_by FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 4. Company Eligibility Table
CREATE TABLE IF NOT EXISTS company_eligibility (
    id BIGINT NOT NULL AUTO_INCREMENT,
    company_id BIGINT NOT NULL,
    required_department VARCHAR(255) NOT NULL,
    minimum_cgpa DECIMAL(4,2) NOT NULL,
    max_allowed_backlogs INT NOT NULL,
    required_graduation_year INT NOT NULL,
    minimum_tenth_percentage DECIMAL(5,2) NULL DEFAULT 0.00,
    minimum_twelfth_percentage DECIMAL(5,2) NULL DEFAULT 0.00,
    allow_history_of_arrears BIT(1) NOT NULL DEFAULT b'1',
    PRIMARY KEY (id),
    CONSTRAINT uk_eligibility_company UNIQUE (company_id),
    CONSTRAINT fk_eligibility_company FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 5. Job Applications Table
CREATE TABLE IF NOT EXISTS job_applications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    company_id BIGINT NOT NULL,
    application_date DATETIME(6) NOT NULL,
    status VARCHAR(40) NOT NULL,
    remarks VARCHAR(500) NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_student_company UNIQUE (student_id, company_id),
    CONSTRAINT fk_applications_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT fk_applications_company FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 6. Placement Results Table
CREATE TABLE IF NOT EXISTS placement_results (
    id BIGINT NOT NULL AUTO_INCREMENT,
    application_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    company_id BIGINT NOT NULL,
    offered_ctc DECIMAL(10,2) NOT NULL,
    job_role VARCHAR(150) NOT NULL,
    selection_date DATE NOT NULL,
    remarks VARCHAR(500) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_result_application UNIQUE (application_id),
    CONSTRAINT fk_results_application FOREIGN KEY (application_id) REFERENCES job_applications(id) ON DELETE CASCADE,
    CONSTRAINT fk_results_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT fk_results_company FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE
) ENGINE=InnoDB;
