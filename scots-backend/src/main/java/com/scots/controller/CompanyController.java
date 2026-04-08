package com.scots.controller;

import com.scots.dto.request.CompanyRequest;
import com.scots.dto.request.RoundRequest;
import com.scots.dto.response.CompanyResponse;
import com.scots.dto.response.RoundResponse;
import com.scots.entity.User;
import com.scots.enums.CompanyStatus;
import com.scots.service.CompanyService;
import com.scots.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final CompanyService companyService;
    private final UserService userService;

    public CompanyController(CompanyService companyService, UserService userService) {
        this.companyService = companyService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<Page<CompanyResponse>> getCompanies(
            @RequestParam(required = false) CompanyStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<CompanyResponse> result;
        if (search != null && !search.isBlank()) {
            result = companyService.searchCompanies(search, pageable);
        } else if (status != null) {
            result = companyService.getCompaniesByStatus(status, pageable);
        } else {
            result = companyService.getAllCompanies(pageable);
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CompanyResponse> getCompanyById(@PathVariable Long id) {
        return ResponseEntity.ok(companyService.getCompanyById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('PLACEMENT_OFFICER')")
    public ResponseEntity<CompanyResponse> createCompany(
            @Valid @RequestBody CompanyRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        User creator = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(companyService.createCompany(request, creator));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PLACEMENT_OFFICER')")
    public ResponseEntity<CompanyResponse> updateCompany(
            @PathVariable Long id,
            @Valid @RequestBody CompanyRequest request) {
        return ResponseEntity.ok(companyService.updateCompany(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('PLACEMENT_OFFICER')")
    public ResponseEntity<Void> deleteCompany(@PathVariable Long id) {
        companyService.deleteCompany(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/rounds")
    public ResponseEntity<List<RoundResponse>> getRounds(@PathVariable Long id) {
        return ResponseEntity.ok(companyService.getRounds(id));
    }

    @PostMapping("/{id}/rounds")
    @PreAuthorize("hasRole('PLACEMENT_OFFICER')")
    public ResponseEntity<RoundResponse> addRound(
            @PathVariable Long id,
            @Valid @RequestBody RoundRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(companyService.addRound(id, request));
    }
}
