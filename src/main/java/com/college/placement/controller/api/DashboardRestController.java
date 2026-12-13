package com.college.placement.controller.api;

import com.college.placement.dto.ApiResponse;
import com.college.placement.dto.DashboardStatsDto;
import com.college.placement.service.DashboardService;
import com.college.placement.service.PlacementResultService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class DashboardRestController {

    private final DashboardService dashboardService;
    private final PlacementResultService placementResultService;

    public DashboardRestController(DashboardService dashboardService,
                                   PlacementResultService placementResultService) {
        this.dashboardService = dashboardService;
        this.placementResultService = placementResultService;
    }

    @GetMapping("/dashboard/stats")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<ApiResponse<DashboardStatsDto>> getStats() {
        return ResponseEntity.ok(ApiResponse.ok("Dashboard statistics fetched", dashboardService.getOverallStats()));
    }

    @GetMapping("/placements")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getPlacementResults() {
        List<Map<String, Object>> results = placementResultService.getAllPlacementResults().stream()
                .map(r -> Map.<String, Object>of(
                        "id", r.getId(),
                        "studentName", r.getStudent().getFullName(),
                        "registrationNumber", r.getStudent().getRegistrationNumber(),
                        "department", r.getStudent().getDepartment(),
                        "companyName", r.getCompany().getCompanyName(),
                        "jobRole", r.getJobRole(),
                        "offeredCtc", r.getOfferedCtc(),
                        "selectionDate", r.getSelectionDate()
                ))
                .toList();
        return ResponseEntity.ok(ApiResponse.ok("Placement results fetched", results));
    }
}
