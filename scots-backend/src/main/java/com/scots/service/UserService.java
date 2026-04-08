package com.scots.service;

import com.scots.dto.request.UserCreateRequest;
import com.scots.dto.response.UserResponse;
import com.scots.entity.User;
import com.scots.enums.Role;
import com.scots.exception.BadRequestException;
import com.scots.exception.ResourceNotFoundException;
import com.scots.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    public static final List<String> DEPARTMENTS = List.of(
            "CSE", "AI&DS", "IT", "AI&ML", "ECE", "EEE", "MECH", "CSBS"
    );

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Page<UserResponse> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::toResponse);
    }

    public Page<UserResponse> getUsersByRole(Role role, Pageable pageable) {
        return userRepository.findByRole(role, pageable).map(this::toResponse);
    }

    public Page<UserResponse> getUsersByDepartment(String department, Role role, Pageable pageable) {
        return userRepository.findByDepartmentAndRole(department, role, pageable).map(this::toResponse);
    }

    public Page<UserResponse> getUsersByDepartment(String department, Pageable pageable) {
        return userRepository.findByDepartment(department, pageable).map(this::toResponse);
    }

    public Page<UserResponse> getUsersByClassName(String className, Pageable pageable) {
        return userRepository.findByClassName(className, pageable).map(this::toResponse);
    }

    public Page<UserResponse> searchUsers(String search, Pageable pageable) {
        return userRepository.searchUsers(search, pageable).map(this::toResponse);
    }

    public UserResponse getUserById(Long id) {
        return toResponse(findById(id));
    }

    @Transactional
    public UserResponse createUser(UserCreateRequest request, User creator) {
        validateCreationPermission(creator, request.role());

        if (userRepository.existsByUsername(request.username())) {
            throw new BadRequestException("Username already exists: " + request.username());
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Email already exists: " + request.email());
        }

        // Determine the actual department and className based on creator's role
        String effectiveDepartment = resolveEffectiveDepartment(creator, request);
        String effectiveClassName = resolveEffectiveClassName(creator, request);

        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .fullName(request.fullName())
                .role(request.role())
                .department(effectiveDepartment)
                .className(effectiveClassName)
                .createdBy(creator)
                .build();

        return toResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse updateUser(Long id, UserCreateRequest request) {
        User user = findById(id);

        if (!user.getUsername().equals(request.username()) && userRepository.existsByUsername(request.username())) {
            throw new BadRequestException("Username already exists: " + request.username());
        }
        if (!user.getEmail().equals(request.email()) && userRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Email already exists: " + request.email());
        }

        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setFullName(request.fullName());
        user.setRole(request.role());
        user.setDepartment(request.department());
        user.setClassName(request.className());

        if (request.password() != null && !request.password().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.password()));
        }

        return toResponse(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }

    private void validateCreationPermission(User creator, Role targetRole) {
        Role creatorRole = creator.getRole();

        switch (creatorRole) {
            case PRINCIPAL -> {
                if (targetRole != Role.HOD) {
                    throw new BadRequestException("PRINCIPAL can only create HOD accounts");
                }
            }
            case HOD -> {
                if (targetRole != Role.FACULTY) {
                    throw new BadRequestException("HOD can only create FACULTY accounts");
                }
            }
            case FACULTY -> {
                if (targetRole != Role.STUDENT) {
                    throw new BadRequestException("FACULTY can only create STUDENT accounts");
                }
            }
            default -> throw new BadRequestException("You don't have permission to create users");
        }
    }

    private String resolveEffectiveDepartment(User creator, UserCreateRequest request) {
        return switch (creator.getRole()) {
            case PRINCIPAL -> {
                String dept = request.department();
                if (dept == null || dept.isBlank()) {
                    throw new BadRequestException("Department is required when creating HOD");
                }
                if (!DEPARTMENTS.contains(dept)) {
                    throw new BadRequestException("Invalid department: " + dept + ". Valid: " + DEPARTMENTS);
                }
                yield dept;
            }
            case HOD -> creator.getDepartment();
            case FACULTY -> creator.getDepartment();
            default -> request.department();
        };
    }

    private String resolveEffectiveClassName(User creator, UserCreateRequest request) {
        return request.className();
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.getDepartment(),
                user.getClassName(),
                user.getCreatedAt()
        );
    }
}
