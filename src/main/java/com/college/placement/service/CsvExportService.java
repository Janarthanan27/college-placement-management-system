package com.college.placement.service;

import com.college.placement.dto.JobApplicationDto;
import com.college.placement.entity.PlacementResult;
import com.college.placement.entity.Student;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class CsvExportService {

    public byte[] exportPlacementResultsCsv(List<PlacementResult> results) {
        StringBuilder sb = new StringBuilder();
        sb.append("Result ID,Registration No,Student Name,Department,Email,Company Name,Job Role,Offered CTC (LPA),Selection Date,Remarks\n");
        for (PlacementResult result : results) {
            sb.append(result.getId()).append(',')
              .append(escape(result.getStudent().getRegistrationNumber())).append(',')
              .append(escape(result.getStudent().getFullName())).append(',')
              .append(escape(result.getStudent().getDepartment())).append(',')
              .append(escape(result.getStudent().getEmail())).append(',')
              .append(escape(result.getCompany().getCompanyName())).append(',')
              .append(escape(result.getJobRole())).append(',')
              .append(result.getOfferedCtc()).append(',')
              .append(result.getSelectionDate()).append(',')
              .append(escape(result.getRemarks()))
              .append('\n');
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] exportStudentPlacementReportCsv(Student student,
                                                  List<JobApplicationDto> applications,
                                                  List<PlacementResult> results) {
        StringBuilder sb = new StringBuilder();
        sb.append("Student Placement Report\n");
        sb.append("Registration Number,").append(escape(student.getRegistrationNumber())).append('\n');
        sb.append("Full Name,").append(escape(student.getFullName())).append('\n');
        sb.append("Department,").append(escape(student.getDepartment())).append('\n');
        sb.append("Graduation Year,").append(student.getGraduationYear() != null ? student.getGraduationYear() : "").append('\n');
        sb.append("CGPA,").append(student.getCgpa() != null ? student.getCgpa() : "").append('\n');
        sb.append("Current Backlogs,").append(student.getCurrentBacklogs()).append('\n');
        sb.append('\n');
        sb.append("Company Name,Job Role,Package (LPA),Applied Date,Status,Remarks\n");
        for (JobApplicationDto app : applications) {
            sb.append(escape(app.getCompanyName())).append(',')
              .append(escape(app.getJobRole())).append(',')
              .append(app.getPackageCtc()).append(',')
              .append(app.getApplicationDate() != null ? app.getApplicationDate().toLocalDate() : "").append(',')
              .append(escape(app.getStatusDisplayName())).append(',')
              .append(escape(app.getRemarks()))
              .append('\n');
        }
        if (!results.isEmpty()) {
            sb.append('\n');
            sb.append("Selected Offers\n");
            sb.append("Company,Role,Offered CTC (LPA),Selection Date\n");
            for (PlacementResult result : results) {
                sb.append(escape(result.getCompany().getCompanyName())).append(',')
                  .append(escape(result.getJobRole())).append(',')
                  .append(result.getOfferedCtc()).append(',')
                  .append(result.getSelectionDate())
                  .append('\n');
            }
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        String sanitized = value.replace("\"", "\"\"");
        if (sanitized.contains(",") || sanitized.contains("\"") || sanitized.contains("\n")) {
            return "\"" + sanitized + "\"";
        }
        return sanitized;
    }
}
