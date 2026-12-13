# College Placement Management System

A complete, full-stack **College Placement Management System** built with **Java 17+**, **Spring Boot 3**, **Spring MVC**, **Spring Data JPA / Hibernate**, **Spring Security (BCrypt)**, **MySQL**, **Bootstrap 5**, and **Thymeleaf**.

---

## Key Features

### Three Role-Based Portals
1. **Admin (`/admin/dashboard`)**
   - Real-time placement KPIs (total students, companies, eligible students, placed students, placement %, highest CTC).
   - Full CRUD management for **Student Records** and **Company Drives**.
   - Create, enable/disable, and remove **Placement Officer** accounts.
   - Monitor all student applications and export placement reports as **CSV**.

2. **Placement Officer (`/officer/dashboard`)**
   - View and search registered students by name, registration number, or department.
   - Publish upcoming company drives with custom **eligibility criteria**.
   - Run the **Automated Eligibility Checker** to inspect Eligible vs. Ineligible students with detailed reasons.
   - Track student applications and update interview/selection stages (`Applied`, `Shortlisted`, `Aptitude Test`, `Technical Interview`, `HR Interview`, `Selected`, `Rejected`).
   - Automatically generates `placement_results` entries when a student is marked `Selected`.
   - Export selection reports to **CSV**.

3. **Student (`/student/dashboard`)**
   - Self-registration with BCrypt password hashing and immediate login.
   - Manage personal and academic details (CGPA, 10th/12th %, active backlogs, history of arrears) and **upload resumes (PDF/DOC/DOCX)** or attach a resume URL.
   - View **Profile Completion %** and **Upcoming Drive Alerts**.
   - Dynamically check **Eligible / Not Eligible** status (with exact mismatch explanations) for every company drive.
   - Apply for eligible drives (with duplicate application prevention and deadline checks).
   - Track real-time application status, view placement history, and download personal placement report CSV.

---

## Tech Stack

- **Backend:** Java 17+, Spring Boot 3.2.5, Spring MVC, Spring Data JPA, Hibernate, Spring Security, Bean Validation
- **Database:** MySQL 8 (plus H2 for automated tests)
- **Frontend:** HTML5, CSS3, JavaScript, Bootstrap 5.3, Bootstrap Icons, Thymeleaf
- **Build Tool:** Apache Maven

---

## Project Architecture

```
src/main/java/com/college/placement/
├── config/          # SecurityConfig, DataInitializer
├── controller/      # AuthController, AdminController, OfficerController, StudentController, ResumeController
│   └── api/         # REST API controllers (/api/auth, /api/students, /api/companies, /api/eligibility, /api/applications, /api/dashboard)
├── dto/             # Request/Response DTOs with Jakarta Bean Validation
├── entity/          # User, Student, Company, CompanyEligibility, JobApplication, PlacementResult, Role, ApplicationStatus
├── exception/       # ResourceNotFoundException, BusinessRuleException, GlobalExceptionHandler
├── repository/      # Spring Data JPA repositories with custom search queries
├── security/        # CustomUserDetails, CustomUserDetailsService, CustomAuthenticationSuccessHandler
└── service/         # Business logic, EligibilityService, CsvExportService, FileStorageService
```

---

## Database Setup (MySQL)

1. Ensure MySQL 8 is running locally on port `3306`.
2. Configure database credentials using environment variables or directly in `src/main/resources/application.properties`:
   - `DB_HOST` (default: `localhost`)
   - `DB_PORT` (default: `3306`)
   - `DB_NAME` (default: `college_placement_db`)
   - `DB_USERNAME` (default: `root`)
   - `DB_PASSWORD` (default: `root`)
3. Optionally, run the standalone SQL scripts in MySQL Workbench:
   - `src/main/resources/sql/schema.sql`
   - `src/main/resources/sql/sample-data.sql`
   *(Note: On first startup against an empty database, Hibernate automatically creates the schema and `DataInitializer` seeds sample accounts, companies, applications, and placement results.)*

---

## Running the Application

Set `JAVA_HOME` to JDK 17+ and run with Maven:

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
mvn spring-boot:run
```

Then open: **http://localhost:8080**

### Running Unit & Integration Tests

```powershell
mvn test
```

---

## Sample Login Credentials

All seeded demo accounts use password: **`Password@123`**

| Role | Email | Password |
| :--- | :--- | :--- |
| **Admin** | `admin@college.edu` | `Password@123` |
| **Placement Officer** | `officer@college.edu` | `Password@123` |
| **Student (IT - Placed)** | `arjun.it@college.edu` | `Password@123` |
| **Student (CSE)** | `sneha.cse@college.edu` | `Password@123` |
| **Student (ECE - Backlog)** | `vikram.ece@college.edu` | `Password@123` |
| **Student (IT)** | `ananya.it@college.edu` | `Password@123` |

---

## REST API Endpoints

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Public | Register a new student |
| `GET` | `/api/auth/me` | Authenticated | Current user profile & role |
| `GET` | `/api/students?keyword=&department=` | Admin, Officer | Search/list students |
| `POST` | `/api/students` | Admin | Create student |
| `PUT` | `/api/students/{id}` | Admin, Owner | Update student profile |
| `DELETE` | `/api/students/{id}` | Admin | Delete student |
| `GET` | `/api/companies?keyword=&department=` | Authenticated | List/filter companies |
| `POST` | `/api/companies` | Admin, Officer | Create company drive & eligibility |
| `PUT` | `/api/companies/{id}` | Admin, Officer | Update company drive |
| `DELETE` | `/api/companies/{id}` | Admin | Delete company drive |
| `GET` | `/api/eligibility/check?studentId=&companyId=` | Authenticated | Check student eligibility |
| `GET` | `/api/eligibility/company/{companyId}` | Admin, Officer | Eligibility report for a company |
| `GET` | `/api/eligibility/my-drives` | Student | Check logged-in student's eligibility |
| `GET` | `/api/applications?companyId=&status=` | Admin, Officer | List/filter applications |
| `GET` | `/api/applications/my` | Student | Logged-in student's applications |
| `POST` | `/api/applications/apply/{companyId}` | Student | Apply for a company drive |
| `PATCH` | `/api/applications/{id}/status` | Admin, Officer | Update application status |
| `GET` | `/api/dashboard/stats` | Admin, Officer | Live placement dashboard KPIs |
| `GET` | `/api/placements` | Admin, Officer | Confirmed placement results |
