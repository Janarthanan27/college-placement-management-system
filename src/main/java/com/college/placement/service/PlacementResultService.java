package com.college.placement.service;

import com.college.placement.entity.PlacementResult;
import com.college.placement.repository.PlacementResultRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PlacementResultService {

    private final PlacementResultRepository placementResultRepository;

    public PlacementResultService(PlacementResultRepository placementResultRepository) {
        this.placementResultRepository = placementResultRepository;
    }

    public List<PlacementResult> getAllPlacementResults() {
        return placementResultRepository.findAllWithDetailsOrderBySelectionDateDesc();
    }

    public List<PlacementResult> getPlacementResultsForStudent(Long studentId) {
        return placementResultRepository.findByStudentIdWithDetails(studentId);
    }
}
