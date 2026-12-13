package com.college.placement.controller.api;

import com.college.placement.dto.ApiResponse;
import com.college.placement.dto.CompanyDto;
import com.college.placement.entity.Company;
import com.college.placement.entity.User;
import com.college.placement.security.CustomUserDetails;
import com.college.placement.service.CompanyService;
import com.college.placement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/companies")
public class CompanyRestController {

    private final CompanyService companyService;
    private final UserService userService;

    public CompanyRestController(CompanyService companyService, UserService userService) {
        this.companyService = companyService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CompanyDto>>> listCompanies(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String department) {
        List<CompanyDto> list = companyService.searchCompanies(keyword, department)
                .stream()
                .map(companyService::toDto)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok("Companies fetched successfully", list));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CompanyDto>> getCompany(@PathVariable Long id) {
        Company company = companyService.getCompanyById(id);
        return ResponseEntity.ok(ApiResponse.ok("Company fetched", companyService.toDto(company)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<ApiResponse<CompanyDto>> createCompany(
            @Valid @RequestBody CompanyDto dto,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        User user = userService.findByEmail(userDetails.getUsername());
        Company created = companyService.createCompany(dto, user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Company drive created successfully", companyService.toDto(created)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<ApiResponse<CompanyDto>> updateCompany(
            @PathVariable Long id,
            @Valid @RequestBody CompanyDto dto) {
        Company updated = companyService.updateCompany(id, dto);
        return ResponseEntity.ok(ApiResponse.ok("Company drive updated", companyService.toDto(updated)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteCompany(@PathVariable Long id) {
        companyService.deleteCompany(id);
        return ResponseEntity.ok(ApiResponse.ok("Company deleted successfully", null));
    }
}
