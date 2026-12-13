package com.college.placement.repository;

import com.college.placement.entity.PlacementResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PlacementResultRepository extends JpaRepository<PlacementResult, Long> {

    Optional<PlacementResult> findByApplicationId(Long applicationId);

    @Query("SELECT p FROM PlacementResult p JOIN FETCH p.student s JOIN FETCH p.company c ORDER BY p.selectionDate DESC, p.id DESC")
    List<PlacementResult> findAllWithDetailsOrderBySelectionDateDesc();

    @Query("SELECT p FROM PlacementResult p JOIN FETCH p.student s JOIN FETCH p.company c WHERE s.id = :studentId ORDER BY p.selectionDate DESC")
    List<PlacementResult> findByStudentIdWithDetails(@Param("studentId") Long studentId);

    @Query("SELECT COUNT(DISTINCT p.student.id) FROM PlacementResult p")
    long countDistinctPlacedStudents();
}
