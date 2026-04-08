package com.scots.controller;

import com.scots.dto.request.ApplicationRequest;
import com.scots.dto.request.ApplicationUpdateRequest;
import com.scots.dto.response.ApplicationResponse;
import com.scots.entity.User;
import com.scots.enums.ApplicationStatus;
import com.scots.service.ApplicationService;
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

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;
    private final UserService userService;

    public ApplicationController(ApplicationService applicationService, UserService userService) {
        this.applicationService = applicationService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<Page<ApplicationResponse>> getApplications(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String className,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "appliedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<ApplicationResponse> result;

        // Student with status filter — combined query
        if (studentId != null && status != null) {
            result = applicationService.getApplicationsByStudentAndStatus(studentId, status, pageable);
        } else if (studentId != null) {
            result = applicationService.getApplicationsByStudent(studentId, pageable);
        } else if (companyId != null) {
            result = applicationService.getApplicationsByCompany(companyId, pageable);
        } else if (status != null) {
            result = applicationService.getApplicationsByStatus(status, pageable);
        } else if (department != null) {
            result = applicationService.getApplicationsByDepartment(department, pageable);
        } else if (className != null) {
            result = applicationService.getApplicationsByClassName(className, pageable);
        } else {
            result = applicationService.getAllApplications(pageable);
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApplicationResponse> getApplicationById(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.getApplicationById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApplicationResponse> createApplication(
            @Valid @RequestBody ApplicationRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        User student = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.createApplication(request, student));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PRINCIPAL', 'HOD', 'FACULTY', 'PLACEMENT_OFFICER')")
    public ResponseEntity<ApplicationResponse> updateApplication(
            @PathVariable Long id,
            @RequestBody ApplicationUpdateRequest request) {
        return ResponseEntity.ok(applicationService.updateApplication(id, request));
    }
}
