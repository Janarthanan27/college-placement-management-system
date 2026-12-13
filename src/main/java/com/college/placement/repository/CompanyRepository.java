package com.college.placement.repository;

import com.college.placement.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    List<Company> findAllByOrderByDriveDateAsc();

    List<Company> findByActiveTrueAndDriveDateGreaterThanEqualOrderByDriveDateAsc(LocalDate date);

    @Query("SELECT c FROM Company c LEFT JOIN FETCH c.eligibility e WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(c.companyName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.jobRole) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.jobLocation) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:department IS NULL OR :department = '' OR " +
           "LOWER(e.requiredDepartment) = 'all' OR " +
           "LOWER(e.requiredDepartment) LIKE LOWER(CONCAT('%', :department, '%'))) " +
           "ORDER BY c.driveDate ASC")
    List<Company> searchCompanies(@Param("keyword") String keyword, @Param("department") String department);
}
