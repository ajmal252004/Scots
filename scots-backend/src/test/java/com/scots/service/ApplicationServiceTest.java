package com.scots.service;

import com.scots.dto.request.ApplicationRequest;
import com.scots.dto.request.ApplicationUpdateRequest;
import com.scots.dto.response.ApplicationResponse;
import com.scots.entity.*;
import com.scots.enums.ApplicationStatus;
import com.scots.enums.CompanyStatus;
import com.scots.enums.Role;
import com.scots.enums.RoundResult;
import com.scots.exception.BadRequestException;
import com.scots.exception.ResourceNotFoundException;
import com.scots.repository.*;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock private ApplicationRepository applicationRepository;
    @Mock private ApplicationRoundRepository applicationRoundRepository;
    @Mock private CompanyRepository companyRepository;
    @Mock private RoundRepository roundRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private ApplicationService applicationService;

    private User student;
    private User student2;
    private Company company;
    private Company company2;

    @BeforeEach
    void setUp() {
        student = User.builder().id(1L).username("student1").fullName("Test Student")
                .role(Role.STUDENT).department("CSE").className("CSE-A").build();
        student2 = User.builder().id(2L).username("student2").fullName("Another Student")
                .role(Role.STUDENT).department("EC").className("EC-A").build();
        company = Company.builder().id(1L).name("Google").roleOffered("SDE")
                .packageLpa(45.0).status(CompanyStatus.UPCOMING).build();
        company2 = Company.builder().id(2L).name("Microsoft").roleOffered("SWE")
                .packageLpa(40.0).status(CompanyStatus.ONGOING).build();
    }

    @Nested
    @DisplayName("Create Application Tests")
    class CreateApplicationTests {

        @Test
        @DisplayName("Student can apply to company successfully")
        void studentCanApply() {
            ApplicationRequest request = new ApplicationRequest(1L);

            when(applicationRepository.existsByStudentIdAndCompanyId(1L, 1L)).thenReturn(false);
            when(companyRepository.findById(1L)).thenReturn(Optional.of(company));
            when(applicationRoundRepository.findByApplicationId(any())).thenReturn(List.of());
            when(applicationRepository.save(any(Application.class))).thenAnswer(inv -> {
                Application a = inv.getArgument(0);
                a.setId(1L);
                return a;
            });

            ApplicationResponse response = applicationService.createApplication(request, student);

            assertThat(response).isNotNull();
            assertThat(response.studentName()).isEqualTo("Test Student");
            assertThat(response.companyName()).isEqualTo("Google");
            assertThat(response.status()).isEqualTo(ApplicationStatus.APPLIED);
            assertThat(response.studentDepartment()).isEqualTo("CSE");
            assertThat(response.studentClassName()).isEqualTo("CSE-A");
            verify(applicationRepository).save(any(Application.class));
        }

        @Test
        @DisplayName("Duplicate application throws BadRequestException")
        void duplicateApplicationThrows() {
            ApplicationRequest request = new ApplicationRequest(1L);

            when(applicationRepository.existsByStudentIdAndCompanyId(1L, 1L)).thenReturn(true);

            assertThatThrownBy(() -> applicationService.createApplication(request, student))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("already applied");
        }

        @Test
        @DisplayName("Application to non-existent company throws ResourceNotFoundException")
        void applicationToNonExistentCompanyThrows() {
            ApplicationRequest request = new ApplicationRequest(999L);

            when(applicationRepository.existsByStudentIdAndCompanyId(1L, 999L)).thenReturn(false);
            when(companyRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> applicationService.createApplication(request, student))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Company not found");
        }

        @Test
        @DisplayName("New application defaults to APPLIED status")
        void newApplicationDefaultsToApplied() {
            ApplicationRequest request = new ApplicationRequest(1L);

            when(applicationRepository.existsByStudentIdAndCompanyId(1L, 1L)).thenReturn(false);
            when(companyRepository.findById(1L)).thenReturn(Optional.of(company));
            when(applicationRoundRepository.findByApplicationId(any())).thenReturn(List.of());
            when(applicationRepository.save(any(Application.class))).thenAnswer(inv -> {
                Application a = inv.getArgument(0);
                a.setId(1L);
                return a;
            });

            ApplicationResponse response = applicationService.createApplication(request, student);

            assertThat(response.status()).isEqualTo(ApplicationStatus.APPLIED);
        }
    }

    @Nested
    @DisplayName("Query Application Tests")
    class QueryApplicationTests {

        @Test
        @DisplayName("Get applications by student and status returns filtered results")
        void getByStudentAndStatus() {
            Pageable pageable = PageRequest.of(0, 10);
            Application app = Application.builder()
                    .id(1L).student(student).company(company)
                    .status(ApplicationStatus.SELECTED)
                    .appliedAt(LocalDateTime.now()).build();

            when(applicationRepository.findByStudentIdAndStatus(1L, ApplicationStatus.SELECTED, pageable))
                    .thenReturn(new PageImpl<>(List.of(app)));
            when(applicationRoundRepository.findByApplicationId(1L)).thenReturn(List.of());

            Page<ApplicationResponse> result = applicationService
                    .getApplicationsByStudentAndStatus(1L, ApplicationStatus.SELECTED, pageable);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).status()).isEqualTo(ApplicationStatus.SELECTED);
        }

        @Test
        @DisplayName("Get applications by student and status returns empty for non-matching status")
        void getByStudentAndStatusReturnsEmpty() {
            Pageable pageable = PageRequest.of(0, 10);

            when(applicationRepository.findByStudentIdAndStatus(1L, ApplicationStatus.REJECTED, pageable))
                    .thenReturn(new PageImpl<>(List.of()));

            Page<ApplicationResponse> result = applicationService
                    .getApplicationsByStudentAndStatus(1L, ApplicationStatus.REJECTED, pageable);

            assertThat(result.getContent()).isEmpty();
        }

        @Test
        @DisplayName("Get all applications returns paged results")
        void getAllApplications() {
            Pageable pageable = PageRequest.of(0, 10);
            Application app = Application.builder()
                    .id(1L).student(student).company(company)
                    .status(ApplicationStatus.APPLIED)
                    .appliedAt(LocalDateTime.now()).build();

            when(applicationRepository.findAll(pageable))
                    .thenReturn(new PageImpl<>(List.of(app)));
            when(applicationRoundRepository.findByApplicationId(1L)).thenReturn(List.of());

            Page<ApplicationResponse> result = applicationService.getAllApplications(pageable);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getTotalElements()).isEqualTo(1);
        }

        @Test
        @DisplayName("Get applications by status filters correctly")
        void getByStatus() {
            Pageable pageable = PageRequest.of(0, 10);
            Application app1 = Application.builder()
                    .id(1L).student(student).company(company)
                    .status(ApplicationStatus.APPLIED)
                    .appliedAt(LocalDateTime.now()).build();

            when(applicationRepository.findByStatus(ApplicationStatus.APPLIED, pageable))
                    .thenReturn(new PageImpl<>(List.of(app1)));
            when(applicationRoundRepository.findByApplicationId(1L)).thenReturn(List.of());

            Page<ApplicationResponse> result = applicationService
                    .getApplicationsByStatus(ApplicationStatus.APPLIED, pageable);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).status()).isEqualTo(ApplicationStatus.APPLIED);
        }

        @Test
        @DisplayName("Get applications by department returns scoped results")
        void getByDepartment() {
            Pageable pageable = PageRequest.of(0, 10);
            Application app = Application.builder()
                    .id(1L).student(student).company(company)
                    .status(ApplicationStatus.APPLIED)
                    .appliedAt(LocalDateTime.now()).build();

            when(applicationRepository.findByStudentDepartment("CSE", pageable))
                    .thenReturn(new PageImpl<>(List.of(app)));
            when(applicationRoundRepository.findByApplicationId(1L)).thenReturn(List.of());

            Page<ApplicationResponse> result = applicationService
                    .getApplicationsByDepartment("CSE", pageable);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).studentDepartment()).isEqualTo("CSE");
        }

        @Test
        @DisplayName("Get applications by className returns class-scoped results")
        void getByClassName() {
            Pageable pageable = PageRequest.of(0, 10);
            Application app = Application.builder()
                    .id(1L).student(student).company(company)
                    .status(ApplicationStatus.IN_PROGRESS)
                    .appliedAt(LocalDateTime.now()).build();

            when(applicationRepository.findByStudentClassName("CSE-A", pageable))
                    .thenReturn(new PageImpl<>(List.of(app)));
            when(applicationRoundRepository.findByApplicationId(1L)).thenReturn(List.of());

            Page<ApplicationResponse> result = applicationService
                    .getApplicationsByClassName("CSE-A", pageable);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).studentClassName()).isEqualTo("CSE-A");
        }

        @Test
        @DisplayName("Get applications by student returns only that student's applications")
        void getByStudent() {
            Pageable pageable = PageRequest.of(0, 10);
            Application app = Application.builder()
                    .id(1L).student(student).company(company)
                    .status(ApplicationStatus.APPLIED)
                    .appliedAt(LocalDateTime.now()).build();

            when(applicationRepository.findByStudentId(1L, pageable))
                    .thenReturn(new PageImpl<>(List.of(app)));
            when(applicationRoundRepository.findByApplicationId(1L)).thenReturn(List.of());

            Page<ApplicationResponse> result = applicationService
                    .getApplicationsByStudent(1L, pageable);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).studentId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("Get applications by company returns only that company's applications")
        void getByCompany() {
            Pageable pageable = PageRequest.of(0, 10);
            Application app = Application.builder()
                    .id(1L).student(student).company(company)
                    .status(ApplicationStatus.IN_PROGRESS)
                    .appliedAt(LocalDateTime.now()).build();

            when(applicationRepository.findByCompanyId(1L, pageable))
                    .thenReturn(new PageImpl<>(List.of(app)));
            when(applicationRoundRepository.findByApplicationId(1L)).thenReturn(List.of());

            Page<ApplicationResponse> result = applicationService
                    .getApplicationsByCompany(1L, pageable);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).companyId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("Get application by ID returns correct application")
        void getById() {
            Application app = Application.builder()
                    .id(1L).student(student).company(company)
                    .status(ApplicationStatus.APPLIED)
                    .appliedAt(LocalDateTime.now()).build();

            when(applicationRepository.findById(1L)).thenReturn(Optional.of(app));
            when(applicationRoundRepository.findByApplicationId(1L)).thenReturn(List.of());

            ApplicationResponse response = applicationService.getApplicationById(1L);

            assertThat(response).isNotNull();
            assertThat(response.id()).isEqualTo(1L);
            assertThat(response.studentName()).isEqualTo("Test Student");
        }

        @Test
        @DisplayName("Get application by non-existent ID throws ResourceNotFoundException")
        void getByIdThrowsNotFound() {
            when(applicationRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> applicationService.getApplicationById(999L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Application not found");
        }
    }

    @Nested
    @DisplayName("Update Application Tests")
    class UpdateApplicationTests {

        @Test
        @DisplayName("Update application status")
        void updateStatus() {
            Application app = Application.builder()
                    .id(1L).student(student).company(company)
                    .status(ApplicationStatus.APPLIED)
                    .appliedAt(LocalDateTime.now()).build();

            when(applicationRepository.findById(1L)).thenReturn(Optional.of(app));
            when(applicationRepository.save(any(Application.class))).thenReturn(app);
            when(applicationRoundRepository.findByApplicationId(1L)).thenReturn(List.of());

            ApplicationUpdateRequest request = new ApplicationUpdateRequest(
                    ApplicationStatus.SELECTED, null, null, null, null
            );

            ApplicationResponse response = applicationService.updateApplication(1L, request);

            assertThat(response.status()).isEqualTo(ApplicationStatus.SELECTED);
        }

        @Test
        @DisplayName("Set current round transitions APPLIED to IN_PROGRESS")
        void setCurrentRoundTransitionsStatus() {
            Application app = Application.builder()
                    .id(1L).student(student).company(company)
                    .status(ApplicationStatus.APPLIED)
                    .appliedAt(LocalDateTime.now()).build();

            Round round = Round.builder()
                    .id(1L).company(company).roundName("Technical").roundOrder(1).build();

            when(applicationRepository.findById(1L)).thenReturn(Optional.of(app));
            when(roundRepository.findById(1L)).thenReturn(Optional.of(round));
            when(applicationRepository.save(any(Application.class))).thenAnswer(inv -> inv.getArgument(0));
            when(applicationRoundRepository.findByApplicationId(1L)).thenReturn(List.of());

            ApplicationUpdateRequest request = new ApplicationUpdateRequest(
                    null, 1L, null, null, null
            );

            ApplicationResponse response = applicationService.updateApplication(1L, request);

            assertThat(response.status()).isEqualTo(ApplicationStatus.IN_PROGRESS);
            assertThat(response.currentRoundName()).isEqualTo("Technical");
        }

        @Test
        @DisplayName("Adding a failed round result sets status to REJECTED")
        void failedRoundSetsRejected() {
            Application app = Application.builder()
                    .id(1L).student(student).company(company)
                    .status(ApplicationStatus.IN_PROGRESS)
                    .appliedAt(LocalDateTime.now()).build();

            Round round = Round.builder()
                    .id(1L).company(company).roundName("Technical").roundOrder(1).build();

            when(applicationRepository.findById(1L)).thenReturn(Optional.of(app));
            when(roundRepository.findById(1L)).thenReturn(Optional.of(round));
            when(applicationRoundRepository.findByApplicationIdAndRoundId(1L, 1L))
                    .thenReturn(Optional.empty());
            when(applicationRoundRepository.save(any(ApplicationRound.class)))
                    .thenAnswer(inv -> inv.getArgument(0));
            when(applicationRepository.save(any(Application.class))).thenAnswer(inv -> inv.getArgument(0));
            when(applicationRoundRepository.findByApplicationId(1L)).thenReturn(List.of());

            ApplicationUpdateRequest request = new ApplicationUpdateRequest(
                    null, null, 1L, RoundResult.FAILED, "Did not pass coding round"
            );

            ApplicationResponse response = applicationService.updateApplication(1L, request);

            assertThat(response.status()).isEqualTo(ApplicationStatus.REJECTED);
        }

        @Test
        @DisplayName("Adding a passed round result does not change status")
        void passedRoundKeepsStatus() {
            Application app = Application.builder()
                    .id(1L).student(student).company(company)
                    .status(ApplicationStatus.IN_PROGRESS)
                    .appliedAt(LocalDateTime.now()).build();

            Round round = Round.builder()
                    .id(1L).company(company).roundName("Technical").roundOrder(1).build();

            when(applicationRepository.findById(1L)).thenReturn(Optional.of(app));
            when(roundRepository.findById(1L)).thenReturn(Optional.of(round));
            when(applicationRoundRepository.findByApplicationIdAndRoundId(1L, 1L))
                    .thenReturn(Optional.empty());
            when(applicationRoundRepository.save(any(ApplicationRound.class)))
                    .thenAnswer(inv -> inv.getArgument(0));
            when(applicationRepository.save(any(Application.class))).thenAnswer(inv -> inv.getArgument(0));
            when(applicationRoundRepository.findByApplicationId(1L)).thenReturn(List.of());

            ApplicationUpdateRequest request = new ApplicationUpdateRequest(
                    null, null, 1L, RoundResult.PASSED, "Cleared successfully"
            );

            ApplicationResponse response = applicationService.updateApplication(1L, request);

            assertThat(response.status()).isEqualTo(ApplicationStatus.IN_PROGRESS);
        }

        @Test
        @DisplayName("Update non-existent application throws ResourceNotFoundException")
        void updateNonExistentThrows() {
            when(applicationRepository.findById(999L)).thenReturn(Optional.empty());

            ApplicationUpdateRequest request = new ApplicationUpdateRequest(
                    ApplicationStatus.SELECTED, null, null, null, null
            );

            assertThatThrownBy(() -> applicationService.updateApplication(999L, request))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("Setting current round to non-existent round throws ResourceNotFoundException")
        void setNonExistentRoundThrows() {
            Application app = Application.builder()
                    .id(1L).student(student).company(company)
                    .status(ApplicationStatus.APPLIED)
                    .appliedAt(LocalDateTime.now()).build();

            when(applicationRepository.findById(1L)).thenReturn(Optional.of(app));
            when(roundRepository.findById(999L)).thenReturn(Optional.empty());

            ApplicationUpdateRequest request = new ApplicationUpdateRequest(
                    null, 999L, null, null, null
            );

            assertThatThrownBy(() -> applicationService.updateApplication(1L, request))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Round not found");
        }
    }
}
