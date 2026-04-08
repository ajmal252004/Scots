package com.scots.controller;

import com.scots.dto.request.UserCreateRequest;
import com.scots.dto.response.UserResponse;
import com.scots.entity.User;
import com.scots.enums.Role;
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
@RequestMapping("/api/users")
@PreAuthorize("hasAnyRole('PRINCIPAL', 'HOD', 'FACULTY')")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<Page<UserResponse>> getUsers(
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String className,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @AuthenticationPrincipal UserDetails userDetails) {

        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        User currentUser = userService.findByUsername(userDetails.getUsername());
        Page<UserResponse> result;

        if (search != null && !search.isBlank()) {
            result = userService.searchUsers(search, pageable);
        } else if (currentUser.getRole() == Role.HOD) {
            // HOD sees only their department
            if (role != null) {
                result = userService.getUsersByDepartment(currentUser.getDepartment(), role, pageable);
            } else {
                result = userService.getUsersByDepartment(currentUser.getDepartment(), pageable);
            }
        } else if (currentUser.getRole() == Role.FACULTY) {
            // Faculty sees only their class
            if (currentUser.getClassName() != null) {
                result = userService.getUsersByClassName(currentUser.getClassName(), pageable);
            } else {
                result = userService.getUsersByDepartment(currentUser.getDepartment(), pageable);
            }
        } else {
            // Principal sees all
            if (role != null && department != null) {
                result = userService.getUsersByDepartment(department, role, pageable);
            } else if (role != null) {
                result = userService.getUsersByRole(role, pageable);
            } else {
                result = userService.getAllUsers(pageable);
            }
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @Valid @RequestBody UserCreateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        User creator = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(request, creator));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserCreateRequest request) {
        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PRINCIPAL', 'HOD', 'FACULTY')")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
