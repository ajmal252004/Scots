package com.scots.service;

import com.scots.dto.request.UserCreateRequest;
import com.scots.dto.response.UserResponse;
import com.scots.entity.User;
import com.scots.enums.Role;
import com.scots.exception.BadRequestException;
import com.scots.exception.ResourceNotFoundException;
import com.scots.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User principal;
    private User hod;
    private User faculty;
    private User student;
    private User placementOfficer;

    @BeforeEach
    void setUp() {
        principal = User.builder().id(1L).username("principal").fullName("Test Principal")
                .email("p@test.com").role(Role.PRINCIPAL).build();
        hod = User.builder().id(2L).username("hod").fullName("Test HOD")
                .email("h@test.com").role(Role.HOD).department("CSE").build();
        faculty = User.builder().id(3L).username("faculty").fullName("Test Faculty")
                .email("f@test.com").role(Role.FACULTY).department("CSE").className("CSE-A").build();
        student = User.builder().id(4L).username("student").fullName("Test Student")
                .email("s@test.com").role(Role.STUDENT).department("CSE").className("CSE-A").build();
        placementOfficer = User.builder().id(5L).username("po").fullName("Test PO")
                .email("po@test.com").role(Role.PLACEMENT_OFFICER).build();
    }

    @Nested
    @DisplayName("Creation Permission Tests")
    class CreationPermissionTests {

        @Test
        @DisplayName("PRINCIPAL can create HOD")
        void principalCanCreateHod() {
            UserCreateRequest request = new UserCreateRequest(
                    "new_hod", "newhod@test.com", "pass123",
                    "New HOD", Role.HOD, "CSE", null);

            when(userRepository.existsByUsername("new_hod")).thenReturn(false);
            when(userRepository.existsByEmail("newhod@test.com")).thenReturn(false);
            when(passwordEncoder.encode("pass123")).thenReturn("encoded");
            when(userRepository.save(any(User.class))).thenAnswer(inv -> {
                User u = inv.getArgument(0);
                u.setId(10L);
                u.setCreatedAt(LocalDateTime.now());
                return u;
            });

            UserResponse response = userService.createUser(request, principal);

            assertThat(response).isNotNull();
            assertThat(response.role()).isEqualTo(Role.HOD);
            verify(userRepository).save(any(User.class));
        }

        @Test
        @DisplayName("PRINCIPAL cannot create FACULTY")
        void principalCannotCreateFaculty() {
            UserCreateRequest request = new UserCreateRequest(
                    "new_fac", "fac@test.com", "pass123",
                    "New Faculty", Role.FACULTY, "CSE", "CSE-A");

            assertThatThrownBy(() -> userService.createUser(request, principal))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("PRINCIPAL can only create HOD");
        }

        @Test
        @DisplayName("PRINCIPAL cannot create STUDENT")
        void principalCannotCreateStudent() {
            UserCreateRequest request = new UserCreateRequest(
                    "new_stu", "stu@test.com", "pass123",
                    "New Student", Role.STUDENT, "CSE", "CSE-A");

            assertThatThrownBy(() -> userService.createUser(request, principal))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("PRINCIPAL can only create HOD");
        }

        @Test
        @DisplayName("PRINCIPAL cannot create PLACEMENT_OFFICER")
        void principalCannotCreatePlacementOfficer() {
            UserCreateRequest request = new UserCreateRequest(
                    "new_po", "po@test.com", "pass123",
                    "New PO", Role.PLACEMENT_OFFICER, null, null);

            assertThatThrownBy(() -> userService.createUser(request, principal))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("PRINCIPAL can only create HOD");
        }

        @Test
        @DisplayName("HOD can create FACULTY")
        void hodCanCreateFaculty() {
            UserCreateRequest request = new UserCreateRequest(
                    "new_fac", "fac@test.com", "pass123",
                    "New Faculty", Role.FACULTY, "CSE", "CSE-A");

            when(userRepository.existsByUsername("new_fac")).thenReturn(false);
            when(userRepository.existsByEmail("fac@test.com")).thenReturn(false);
            when(passwordEncoder.encode("pass123")).thenReturn("encoded");
            when(userRepository.save(any(User.class))).thenAnswer(inv -> {
                User u = inv.getArgument(0);
                u.setId(10L);
                u.setCreatedAt(LocalDateTime.now());
                return u;
            });

            UserResponse response = userService.createUser(request, hod);

            assertThat(response.role()).isEqualTo(Role.FACULTY);
        }

        @Test
        @DisplayName("HOD cannot create STUDENT")
        void hodCannotCreateStudent() {
            UserCreateRequest request = new UserCreateRequest(
                    "new_stu", "stu@test.com", "pass123",
                    "New Student", Role.STUDENT, "CSE", "CSE-A");

            assertThatThrownBy(() -> userService.createUser(request, hod))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("HOD can only create FACULTY");
        }

        @Test
        @DisplayName("HOD cannot create HOD")
        void hodCannotCreateHod() {
            UserCreateRequest request = new UserCreateRequest(
                    "hod2", "hod2@test.com", "pass123",
                    "Another HOD", Role.HOD, "EC", null);

            assertThatThrownBy(() -> userService.createUser(request, hod))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("HOD can only create FACULTY");
        }

        @Test
        @DisplayName("FACULTY can create STUDENT")
        void facultyCanCreateStudent() {
            UserCreateRequest request = new UserCreateRequest(
                    "new_stu", "stu@test.com", "pass123",
                    "New Student", Role.STUDENT, "CSE", "CSE-A");

            when(userRepository.existsByUsername("new_stu")).thenReturn(false);
            when(userRepository.existsByEmail("stu@test.com")).thenReturn(false);
            when(passwordEncoder.encode("pass123")).thenReturn("encoded");
            when(userRepository.save(any(User.class))).thenAnswer(inv -> {
                User u = inv.getArgument(0);
                u.setId(10L);
                u.setCreatedAt(LocalDateTime.now());
                return u;
            });

            UserResponse response = userService.createUser(request, faculty);

            assertThat(response.role()).isEqualTo(Role.STUDENT);
        }

        @Test
        @DisplayName("FACULTY cannot create FACULTY")
        void facultyCannotCreateFaculty() {
            UserCreateRequest request = new UserCreateRequest(
                    "fac2", "fac2@test.com", "pass123",
                    "Another faculty", Role.FACULTY, "CSE", "CSE-A");

            assertThatThrownBy(() -> userService.createUser(request, faculty))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("FACULTY can only create STUDENT");
        }

        @Test
        @DisplayName("STUDENT cannot create any users")
        void studentCannotCreateUsers() {
            UserCreateRequest request = new UserCreateRequest(
                    "any", "any@test.com", "pass123",
                    "Any User", Role.STUDENT, "CSE", "CSE-A");

            assertThatThrownBy(() -> userService.createUser(request, student))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("don't have permission");
        }

        @Test
        @DisplayName("PLACEMENT_OFFICER cannot create any users")
        void placementOfficerCannotCreateUsers() {
            UserCreateRequest request = new UserCreateRequest(
                    "any", "any@test.com", "pass123",
                    "Any User", Role.STUDENT, "CSE", "CSE-A");

            assertThatThrownBy(() -> userService.createUser(request, placementOfficer))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("don't have permission");
        }
    }

    @Nested
    @DisplayName("User CRUD Tests")
    class UserCrudTests {

        @Test
        @DisplayName("Duplicate username throws exception")
        void duplicateUsernameThrows() {
            UserCreateRequest request = new UserCreateRequest(
                    "existing", "new@test.com", "pass123",
                    "Test User", Role.HOD, "CSE", null);

            when(userRepository.existsByUsername("existing")).thenReturn(true);

            assertThatThrownBy(() -> userService.createUser(request, principal))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("Username already exists");
        }

        @Test
        @DisplayName("Duplicate email throws exception")
        void duplicateEmailThrows() {
            UserCreateRequest request = new UserCreateRequest(
                    "new_user", "existing@test.com", "pass123",
                    "Test User", Role.HOD, "CSE", null);

            when(userRepository.existsByUsername("new_user")).thenReturn(false);
            when(userRepository.existsByEmail("existing@test.com")).thenReturn(true);

            assertThatThrownBy(() -> userService.createUser(request, principal))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("Email already exists");
        }

        @Test
        @DisplayName("Find by username returns user")
        void findByUsernameReturnsUser() {
            when(userRepository.findByUsername("principal")).thenReturn(Optional.of(principal));

            User found = userService.findByUsername("principal");

            assertThat(found).isNotNull();
            assertThat(found.getRole()).isEqualTo(Role.PRINCIPAL);
        }

        @Test
        @DisplayName("Find by non-existent username throws exception")
        void findByNonExistentUsernameThrows() {
            when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userService.findByUsername("ghost"))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("User not found");
        }

        @Test
        @DisplayName("Find by ID returns user")
        void findByIdReturnsUser() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(principal));

            User found = userService.findById(1L);

            assertThat(found).isNotNull();
            assertThat(found.getId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("Find by non-existent ID throws exception")
        void findByNonExistentIdThrows() {
            when(userRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userService.findById(999L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("User not found");
        }

        @Test
        @DisplayName("Get user by ID returns UserResponse")
        void getUserByIdReturnsResponse() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(principal));

            UserResponse response = userService.getUserById(1L);

            assertThat(response.username()).isEqualTo("principal");
            assertThat(response.role()).isEqualTo(Role.PRINCIPAL);
        }

        @Test
        @DisplayName("Delete existing user succeeds")
        void deleteExistingUserSucceeds() {
            when(userRepository.existsById(4L)).thenReturn(true);

            userService.deleteUser(4L);

            verify(userRepository).deleteById(4L);
        }

        @Test
        @DisplayName("Delete non-existent user throws exception")
        void deleteNonExistentUserThrows() {
            when(userRepository.existsById(999L)).thenReturn(false);

            assertThatThrownBy(() -> userService.deleteUser(999L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("User not found");
        }
    }

    @Nested
    @DisplayName("Update User Tests")
    class UpdateUserTests {

        @Test
        @DisplayName("Update user changes fields correctly")
        void updateUserChangesFields() {
            when(userRepository.findById(4L)).thenReturn(Optional.of(student));
            when(userRepository.existsByUsername("new_student")).thenReturn(false);
            when(userRepository.existsByEmail("new_s@test.com")).thenReturn(false);
            when(passwordEncoder.encode("newpass")).thenReturn("encoded_new");
            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

            UserCreateRequest updateRequest = new UserCreateRequest(
                    "new_student", "new_s@test.com", "newpass",
                    "Updated Student", Role.STUDENT, "EC", "EC-B");

            UserResponse response = userService.updateUser(4L, updateRequest);

            assertThat(response.username()).isEqualTo("new_student");
            assertThat(response.email()).isEqualTo("new_s@test.com");
            assertThat(response.fullName()).isEqualTo("Updated Student");
            assertThat(response.department()).isEqualTo("EC");
            assertThat(response.className()).isEqualTo("EC-B");
        }

        @Test
        @DisplayName("Update user with same username succeeds")
        void updateUserWithSameUsernameSucceeds() {
            when(userRepository.findById(4L)).thenReturn(Optional.of(student));
            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

            UserCreateRequest updateRequest = new UserCreateRequest(
                    "student", "s@test.com", null,
                    "Updated Student", Role.STUDENT, "CSE", "CSE-A");

            UserResponse response = userService.updateUser(4L, updateRequest);

            assertThat(response.fullName()).isEqualTo("Updated Student");
        }

        @Test
        @DisplayName("Update user with taken username throws exception")
        void updateUserWithTakenUsernameThrows() {
            when(userRepository.findById(4L)).thenReturn(Optional.of(student));
            when(userRepository.existsByUsername("principal")).thenReturn(true);

            UserCreateRequest updateRequest = new UserCreateRequest(
                    "principal", "s@test.com", null,
                    "Updated Student", Role.STUDENT, "CSE", "CSE-A");

            assertThatThrownBy(() -> userService.updateUser(4L, updateRequest))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("Username already exists");
        }

        @Test
        @DisplayName("Update user with taken email throws exception")
        void updateUserWithTakenEmailThrows() {
            when(userRepository.findById(4L)).thenReturn(Optional.of(student));
            when(userRepository.existsByEmail("p@test.com")).thenReturn(true);

            UserCreateRequest updateRequest = new UserCreateRequest(
                    "student", "p@test.com", null,
                    "Updated Student", Role.STUDENT, "CSE", "CSE-A");

            assertThatThrownBy(() -> userService.updateUser(4L, updateRequest))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("Email already exists");
        }

        @Test
        @DisplayName("Update user with blank password does not change password")
        void updateUserBlankPasswordNoChange() {
            when(userRepository.findById(4L)).thenReturn(Optional.of(student));
            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

            UserCreateRequest updateRequest = new UserCreateRequest(
                    "student", "s@test.com", "",
                    "Updated Student", Role.STUDENT, "CSE", "CSE-A");

            userService.updateUser(4L, updateRequest);

            verify(passwordEncoder, never()).encode(anyString());
        }
    }

    @Nested
    @DisplayName("Query User Tests")
    class QueryUserTests {

        @Test
        @DisplayName("Get all users returns paged results")
        void getAllUsersReturnsPaged() {
            Pageable pageable = PageRequest.of(0, 10);
            when(userRepository.findAll(pageable))
                    .thenReturn(new PageImpl<>(List.of(principal, hod, faculty, student)));

            Page<UserResponse> result = userService.getAllUsers(pageable);

            assertThat(result.getContent()).hasSize(4);
        }

        @Test
        @DisplayName("Get users by role returns filtered results")
        void getUsersByRoleReturnsFiltered() {
            Pageable pageable = PageRequest.of(0, 10);
            when(userRepository.findByRole(Role.STUDENT, pageable))
                    .thenReturn(new PageImpl<>(List.of(student)));

            Page<UserResponse> result = userService.getUsersByRole(Role.STUDENT, pageable);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).role()).isEqualTo(Role.STUDENT);
        }

        @Test
        @DisplayName("Get users by department returns department-scoped results")
        void getUsersByDepartment() {
            Pageable pageable = PageRequest.of(0, 10);
            when(userRepository.findByDepartment("CSE", pageable))
                    .thenReturn(new PageImpl<>(List.of(hod, faculty, student)));

            Page<UserResponse> result = userService.getUsersByDepartment("CSE", pageable);

            assertThat(result.getContent()).hasSize(3);
        }

        @Test
        @DisplayName("Get users by department and role returns scoped results")
        void getUsersByDepartmentAndRole() {
            Pageable pageable = PageRequest.of(0, 10);
            when(userRepository.findByDepartmentAndRole("CSE", Role.STUDENT, pageable))
                    .thenReturn(new PageImpl<>(List.of(student)));

            Page<UserResponse> result = userService.getUsersByDepartment("CSE", Role.STUDENT, pageable);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).role()).isEqualTo(Role.STUDENT);
        }

        @Test
        @DisplayName("Get users by className returns class-scoped results")
        void getUsersByClassName() {
            Pageable pageable = PageRequest.of(0, 10);
            when(userRepository.findByClassName("CSE-A", pageable))
                    .thenReturn(new PageImpl<>(List.of(student)));

            Page<UserResponse> result = userService.getUsersByClassName("CSE-A", pageable);

            assertThat(result.getContent()).hasSize(1);
        }

        @Test
        @DisplayName("Search users returns matching results")
        void searchUsersReturnsMatching() {
            Pageable pageable = PageRequest.of(0, 10);
            when(userRepository.searchUsers("test", pageable))
                    .thenReturn(new PageImpl<>(List.of(principal, hod)));

            Page<UserResponse> result = userService.searchUsers("test", pageable);

            assertThat(result.getContent()).hasSize(2);
        }
    }

    @Nested
    @DisplayName("Department Validation Tests")
    class DepartmentValidationTests {

        @Test
        @DisplayName("Principal creating HOD without department throws exception")
        void principalCreatingHodWithoutDepartmentThrows() {
            UserCreateRequest request = new UserCreateRequest(
                    "new_hod", "newhod@test.com", "pass123",
                    "New HOD", Role.HOD, null, null);

            assertThatThrownBy(() -> userService.createUser(request, principal))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("Department is required");
        }

        @Test
        @DisplayName("Principal creating HOD with invalid department throws exception")
        void principalCreatingHodWithInvalidDepartmentThrows() {
            UserCreateRequest request = new UserCreateRequest(
                    "new_hod", "newhod@test.com", "pass123",
                    "New HOD", Role.HOD, "INVALID_DEPT", null);

            assertThatThrownBy(() -> userService.createUser(request, principal))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("Invalid department");
        }

        @Test
        @DisplayName("Principal creating HOD with valid department succeeds")
        void principalCreatingHodWithValidDepartmentSucceeds() {
            UserCreateRequest request = new UserCreateRequest(
                    "new_hod", "newhod@test.com", "pass123",
                    "New HOD", Role.HOD, "AI&DS", null);

            when(userRepository.existsByUsername("new_hod")).thenReturn(false);
            when(userRepository.existsByEmail("newhod@test.com")).thenReturn(false);
            when(passwordEncoder.encode("pass123")).thenReturn("encoded");
            when(userRepository.save(any(User.class))).thenAnswer(inv -> {
                User u = inv.getArgument(0);
                u.setId(10L);
                u.setCreatedAt(java.time.LocalDateTime.now());
                return u;
            });

            UserResponse response = userService.createUser(request, principal);

            assertThat(response.department()).isEqualTo("AI&DS");
        }

        @Test
        @DisplayName("HOD creating Faculty forces HOD's own department")
        void hodCreatingFacultyForcesDepartment() {
            UserCreateRequest request = new UserCreateRequest(
                    "new_fac", "fac@test.com", "pass123",
                    "New Faculty", Role.FACULTY, "DIFFERENT_DEPT", "CSE-A");

            when(userRepository.existsByUsername("new_fac")).thenReturn(false);
            when(userRepository.existsByEmail("fac@test.com")).thenReturn(false);
            when(passwordEncoder.encode("pass123")).thenReturn("encoded");
            when(userRepository.save(any(User.class))).thenAnswer(inv -> {
                User u = inv.getArgument(0);
                u.setId(10L);
                u.setCreatedAt(java.time.LocalDateTime.now());
                return u;
            });

            UserResponse response = userService.createUser(request, hod);

            // Should be HOD's department (CSE), not the one in the request
            assertThat(response.department()).isEqualTo("CSE");
        }

        @Test
        @DisplayName("Faculty creating Student forces Faculty's own department")
        void facultyCreatingStudentForcesDepartment() {
            UserCreateRequest request = new UserCreateRequest(
                    "new_stu", "stu@test.com", "pass123",
                    "New Student", Role.STUDENT, "EC", "CSE-A");

            when(userRepository.existsByUsername("new_stu")).thenReturn(false);
            when(userRepository.existsByEmail("stu@test.com")).thenReturn(false);
            when(passwordEncoder.encode("pass123")).thenReturn("encoded");
            when(userRepository.save(any(User.class))).thenAnswer(inv -> {
                User u = inv.getArgument(0);
                u.setId(10L);
                u.setCreatedAt(java.time.LocalDateTime.now());
                return u;
            });

            UserResponse response = userService.createUser(request, faculty);

            assertThat(response.department()).isEqualTo("CSE");
        }

        @Test
        @DisplayName("All valid departments are accepted for HOD creation")
        void allValidDepartmentsAccepted() {
            for (String dept : UserService.DEPARTMENTS) {
                UserCreateRequest request = new UserCreateRequest(
                        "hod_" + dept.toLowerCase().replace("&",""), dept.toLowerCase() + "@test.com",
                        "pass123", "HOD " + dept, Role.HOD, dept, null);

                when(userRepository.existsByUsername(any())).thenReturn(false);
                when(userRepository.existsByEmail(any())).thenReturn(false);
                when(passwordEncoder.encode("pass123")).thenReturn("encoded");
                when(userRepository.save(any(User.class))).thenAnswer(inv -> {
                    User u = inv.getArgument(0);
                    u.setId(10L);
                    u.setCreatedAt(java.time.LocalDateTime.now());
                    return u;
                });

                UserResponse response = userService.createUser(request, principal);
                assertThat(response.department()).isEqualTo(dept);
            }
        }
    }
}
