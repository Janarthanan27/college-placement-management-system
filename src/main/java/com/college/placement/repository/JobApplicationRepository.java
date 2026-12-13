package com.college.placement.repository;

import com.college.placement.entity.ApplicationStatus;
import com.college.placement.entity.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    boolean existsByStudentIdAndCompanyId(Long studentId, Long companyId);

    Optional<JobApplication> findByStudentIdAndCompanyId(Long studentId, Long companyId);

    @Query("SELECT a FROM JobApplication a JOIN FETCH a.company c JOIN FETCH a.student s WHERE s.id = :studentId ORDER BY a.applicationDate DESC")
    List<JobApplication> findByStudentIdOrderByApplicationDateDesc(@Param("studentId") Long studentId);

    @Query("SELECT a FROM JobApplication a JOIN FETCH a.company c JOIN FETCH a.student s WHERE c.id = :companyId ORDER BY a.applicationDate DESC")
    List<JobApplication> findByCompanyIdOrderByApplicationDateDesc(@Param("companyId") Long companyId);

    @Query("SELECT a FROM JobApplication a JOIN FETCH a.company c JOIN FETCH a.student s " +
           "WHERE (:companyId IS NULL OR c.id = :companyId) " +
           "AND (:status IS NULL OR a.status = :status) " +
           "ORDER BY a.applicationDate DESC")
    List<JobApplication> filterApplications(@Param("companyId") Long companyId, @Param("status") ApplicationStatus status);

    @Query("SELECT a FROM JobApplication a JOIN FETCH a.company c JOIN FETCH a.student s ORDER BY a.updatedAt DESC")
    List<JobApplication> findRecentApplications();

    long countByStatus(ApplicationStatus status);

    long countByCompanyId(Long companyId);
}
