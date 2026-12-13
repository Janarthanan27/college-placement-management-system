package com.college.placement.repository;

import com.college.placement.entity.CompanyEligibility;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CompanyEligibilityRepository extends JpaRepository<CompanyEligibility, Long> {
    Optional<CompanyEligibility> findByCompanyId(Long companyId);
}
