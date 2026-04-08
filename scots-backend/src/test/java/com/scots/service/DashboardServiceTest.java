package com.scots.service;

import com.scots.dto.response.DashboardResponse;
import com.scots.entity.User;
import com.scots.enums.ApplicationStatus;
import com.scots.enums.CompanyStatus;
import com.scots.enums.Role;
import com.scots.repository.ApplicationRepository;
import com.scots.repository.CompanyRepository;
import com.scots.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private CompanyRepository companyRepository;
    @Mock private ApplicationRepository applicationRepository;
    @Mock private ApplicationService applicationService;

    @InjectMocks
    private DashboardService dashboardService;

    @BeforeEach
    void setUp() {
        // Common mock setup
        lenient().when(companyRepository.count()).thenReturn(5L);
        lenient().when(applicationRepository.count()).thenReturn(20L);
    }

    @Nested
    @DisplayName("Principal Dashboard Tests")
    class PrincipalDashboardTests {

        @Test
        @DisplayName("Principal dashboard includes college-wide stats and highest package")
        void principalDashboard() {
            User principal = User.builder().id(1L).role(Role.PRINCIPAL).build();

            when(userRepository.countByRole(Role.STUDENT)).thenReturn(50L);
            when(applicationRepository.countDistinctStudentsSelected()).thenReturn(10L);
            when(applicationRepository.findDepartmentWisePlacements()).thenReturn(List.of(
                    new Object[]{"CSE", 5L}, new Object[]{"EC", 3L}
            ));
            when(applicationRepository.findHighestPackageOverall()).thenReturn(45.0);
            when(applicationRepository.findHighestPackagePerDepartment()).thenReturn(List.of(
                    new Object[]{"CSE", 45.0}, new Object[]{"EC", 12.0}
            ));
            when(applicationRepository.findTopCompaniesBySelections()).thenReturn(List.of());
            for (ApplicationStatus s : ApplicationStatus.values()) {
                lenient().when(applicationRepository.countByStatus(s)).thenReturn(5L);
            }
            when(applicationService.getAllApplications(any())).thenReturn(
                    new org.springframework.data.domain.PageImpl<>(List.of()));

            DashboardResponse response = dashboardService.getDashboard(principal);

            assertThat(response.totalStudents()).isEqualTo(50L);
            assertThat(response.totalCompanies()).isEqualTo(5L);
            assertThat(response.placementPercentage()).isEqualTo(20.0);
            assertThat(response.highestPackageOverall()).isEqualTo(45.0);
            assertThat(response.highestPackageByDepartment()).containsEntry("CSE", 45.0);
            assertThat(response.highestPackageByDepartment()).containsEntry("EC", 12.0);
            assertThat(response.departmentWisePlacements()).containsEntry("CSE", 5L);
        }

        @Test
        @DisplayName("Principal dashboard with zero students shows 0% placement rate")
        void principalDashboardZeroStudents() {
            User principal = User.builder().id(1L).role(Role.PRINCIPAL).build();

            when(userRepository.countByRole(Role.STUDENT)).thenReturn(0L);
            when(applicationRepository.countDistinctStudentsSelected()).thenReturn(0L);
            when(applicationRepository.findDepartmentWisePlacements()).thenReturn(List.of());
            when(applicationRepository.findHighestPackageOverall()).thenReturn(null);
            when(applicationRepository.findHighestPackagePerDepartment()).thenReturn(List.of());
            when(applicationRepository.findTopCompaniesBySelections()).thenReturn(List.of());
            for (ApplicationStatus s : ApplicationStatus.values()) {
                lenient().when(applicationRepository.countByStatus(s)).thenReturn(0L);
            }
            when(applicationService.getAllApplications(any())).thenReturn(
                    new org.springframework.data.domain.PageImpl<>(List.of()));

            DashboardResponse response = dashboardService.getDashboard(principal);

            assertThat(response.totalStudents()).isEqualTo(0L);
            assertThat(response.placementPercentage()).isEqualTo(0.0);
        }

        @Test
        @DisplayName("Principal dashboard status breakdown has all statuses")
        void principalDashboardStatusBreakdown() {
            User principal = User.builder().id(1L).role(Role.PRINCIPAL).build();

            when(userRepository.countByRole(Role.STUDENT)).thenReturn(50L);
            when(applicationRepository.countDistinctStudentsSelected()).thenReturn(10L);
            when(applicationRepository.findDepartmentWisePlacements()).thenReturn(List.of());
            when(applicationRepository.findHighestPackageOverall()).thenReturn(45.0);
            when(applicationRepository.findHighestPackagePerDepartment()).thenReturn(List.of());
            when(applicationRepository.findTopCompaniesBySelections()).thenReturn(List.of());
            when(applicationRepository.countByStatus(ApplicationStatus.APPLIED)).thenReturn(8L);
            when(applicationRepository.countByStatus(ApplicationStatus.IN_PROGRESS)).thenReturn(5L);
            when(applicationRepository.countByStatus(ApplicationStatus.SELECTED)).thenReturn(4L);
            when(applicationRepository.countByStatus(ApplicationStatus.REJECTED)).thenReturn(3L);
            when(applicationService.getAllApplications(any())).thenReturn(
                    new org.springframework.data.domain.PageImpl<>(List.of()));

            DashboardResponse response = dashboardService.getDashboard(principal);

            assertThat(response.statusBreakdown()).containsEntry("APPLIED", 8L);
            assertThat(response.statusBreakdown()).containsEntry("IN_PROGRESS", 5L);
            assertThat(response.statusBreakdown()).containsEntry("SELECTED", 4L);
            assertThat(response.statusBreakdown()).containsEntry("REJECTED", 3L);
        }
    }

    @Nested
    @DisplayName("HOD Dashboard Tests")
    class HodDashboardTests {

        @Test
        @DisplayName("HOD dashboard scoped to department")
        void hodDashboard() {
            User hod = User.builder().id(2L).role(Role.HOD).department("CSE").build();

            when(userRepository.countByRoleAndDepartment(Role.STUDENT, "CSE")).thenReturn(30L);
            when(applicationRepository.countDistinctStudentsSelectedByDepartment("CSE")).thenReturn(8L);
            when(applicationRepository.findHighestPackageByDepartment("CSE")).thenReturn(38.0);
            when(applicationRepository.findTopCompaniesBySelections()).thenReturn(List.of());
            for (ApplicationStatus s : ApplicationStatus.values()) {
                lenient().when(applicationRepository.countByStatus(s)).thenReturn(5L);
            }
            when(applicationService.getApplicationsByDepartment(eq("CSE"), any())).thenReturn(
                    new org.springframework.data.domain.PageImpl<>(List.of()));

            DashboardResponse response = dashboardService.getDashboard(hod);

            assertThat(response.totalStudents()).isEqualTo(30L);
            assertThat(response.highestPackageInScope()).isEqualTo(38.0);
            assertThat(response.placementPercentage()).isCloseTo(26.67, within(0.1));
        }

        @Test
        @DisplayName("HOD dashboard with no placements shows 0%")
        void hodDashboardNoPlacements() {
            User hod = User.builder().id(2L).role(Role.HOD).department("EC").build();

            when(userRepository.countByRoleAndDepartment(Role.STUDENT, "EC")).thenReturn(20L);
            when(applicationRepository.countDistinctStudentsSelectedByDepartment("EC")).thenReturn(0L);
            when(applicationRepository.findHighestPackageByDepartment("EC")).thenReturn(null);
            when(applicationRepository.findTopCompaniesBySelections()).thenReturn(List.of());
            for (ApplicationStatus s : ApplicationStatus.values()) {
                lenient().when(applicationRepository.countByStatus(s)).thenReturn(0L);
            }
            when(applicationService.getApplicationsByDepartment(eq("EC"), any())).thenReturn(
                    new org.springframework.data.domain.PageImpl<>(List.of()));

            DashboardResponse response = dashboardService.getDashboard(hod);

            assertThat(response.totalStudents()).isEqualTo(20L);
            assertThat(response.placementPercentage()).isEqualTo(0.0);
        }
    }

    @Nested
    @DisplayName("Faculty Dashboard Tests")
    class FacultyDashboardTests {

        @Test
        @DisplayName("Faculty dashboard scoped to class")
        void facultyDashboard() {
            User faculty = User.builder().id(3L).role(Role.FACULTY)
                    .department("CSE").className("CSE-A").build();

            when(userRepository.findByClassName("CSE-A")).thenReturn(List.of(
                    User.builder().build(), User.builder().build()
            ));
            when(applicationRepository.countDistinctStudentsSelectedByClassName("CSE-A")).thenReturn(1L);
            when(applicationRepository.findHighestPackageByClassName("CSE-A")).thenReturn(6.5);
            for (ApplicationStatus s : ApplicationStatus.values()) {
                lenient().when(applicationRepository.countByStatus(s)).thenReturn(2L);
            }
            when(applicationService.getApplicationsByClassName(eq("CSE-A"), any())).thenReturn(
                    new org.springframework.data.domain.PageImpl<>(List.of()));

            DashboardResponse response = dashboardService.getDashboard(faculty);

            assertThat(response.totalStudents()).isEqualTo(2L);
            assertThat(response.highestPackageInScope()).isEqualTo(6.5);
        }

        @Test
        @DisplayName("Faculty without className falls back to department scope")
        void facultyWithoutClassNameFallsToDepartment() {
            User faculty = User.builder().id(3L).role(Role.FACULTY)
                    .department("CSE").className(null).build();

            when(userRepository.countByRoleAndDepartment(Role.STUDENT, "CSE")).thenReturn(30L);
            when(applicationRepository.countDistinctStudentsSelectedByDepartment("CSE")).thenReturn(5L);
            when(applicationRepository.findHighestPackageByDepartment("CSE")).thenReturn(35.0);
            for (ApplicationStatus s : ApplicationStatus.values()) {
                lenient().when(applicationRepository.countByStatus(s)).thenReturn(3L);
            }
            when(applicationService.getApplicationsByDepartment(eq("CSE"), any())).thenReturn(
                    new org.springframework.data.domain.PageImpl<>(List.of()));

            DashboardResponse response = dashboardService.getDashboard(faculty);

            assertThat(response.totalStudents()).isEqualTo(30L);
            assertThat(response.highestPackageInScope()).isEqualTo(35.0);
        }
    }

    @Nested
    @DisplayName("Placement Officer Dashboard Tests")
    class PlacementOfficerDashboardTests {

        @Test
        @DisplayName("Placement Officer dashboard includes all department stats")
        void placementOfficerDashboard() {
            User po = User.builder().id(5L).role(Role.PLACEMENT_OFFICER).build();

            when(userRepository.countByRole(Role.STUDENT)).thenReturn(100L);
            when(applicationRepository.countDistinctStudentsSelected()).thenReturn(25L);
            when(applicationRepository.findDepartmentWisePlacements()).thenReturn(List.of(
                    new Object[]{"CSE", 15L}, new Object[]{"EC", 10L}
            ));
            when(applicationRepository.findHighestPackageOverall()).thenReturn(45.0);
            when(applicationRepository.findHighestPackagePerDepartment()).thenReturn(List.of(
                    new Object[]{"CSE", 45.0}, new Object[]{"EC", 12.0}
            ));
            when(applicationRepository.findTopCompaniesBySelections()).thenReturn(List.of());
            for (ApplicationStatus s : ApplicationStatus.values()) {
                lenient().when(applicationRepository.countByStatus(s)).thenReturn(10L);
            }
            when(applicationService.getAllApplications(any())).thenReturn(
                    new org.springframework.data.domain.PageImpl<>(List.of()));

            DashboardResponse response = dashboardService.getDashboard(po);

            assertThat(response.totalStudents()).isEqualTo(100L);
            assertThat(response.totalCompanies()).isEqualTo(5L);
            assertThat(response.placementPercentage()).isEqualTo(25.0);
            assertThat(response.highestPackageOverall()).isEqualTo(45.0);
            assertThat(response.departmentWisePlacements()).hasSize(2);
        }

        @Test
        @DisplayName("Placement Officer dashboard has highest package by department")
        void placementOfficerDashboardHighestPackageByDept() {
            User po = User.builder().id(5L).role(Role.PLACEMENT_OFFICER).build();

            when(userRepository.countByRole(Role.STUDENT)).thenReturn(100L);
            when(applicationRepository.countDistinctStudentsSelected()).thenReturn(25L);
            when(applicationRepository.findDepartmentWisePlacements()).thenReturn(List.of());
            when(applicationRepository.findHighestPackageOverall()).thenReturn(45.0);
            when(applicationRepository.findHighestPackagePerDepartment()).thenReturn(List.of(
                    new Object[]{"CSE", 45.0}, new Object[]{"EC", 12.0}, new Object[]{"ME", 8.0}
            ));
            when(applicationRepository.findTopCompaniesBySelections()).thenReturn(List.of());
            for (ApplicationStatus s : ApplicationStatus.values()) {
                lenient().when(applicationRepository.countByStatus(s)).thenReturn(10L);
            }
            when(applicationService.getAllApplications(any())).thenReturn(
                    new org.springframework.data.domain.PageImpl<>(List.of()));

            DashboardResponse response = dashboardService.getDashboard(po);

            assertThat(response.highestPackageByDepartment()).hasSize(3);
            assertThat(response.highestPackageByDepartment().get("CSE")).isEqualTo(45.0);
            assertThat(response.highestPackageByDepartment().get("ME")).isEqualTo(8.0);
        }
    }

    @Nested
    @DisplayName("Student Dashboard Tests")
    class StudentDashboardTests {

        @Test
        @DisplayName("Student dashboard shows personal stats only")
        void studentDashboard() {
            User student = User.builder().id(4L).role(Role.STUDENT)
                    .department("CSE").className("CSE-A").build();

            when(applicationService.getApplicationsByStudent(eq(4L), any())).thenReturn(
                    new org.springframework.data.domain.PageImpl<>(List.of()));
            when(companyRepository.countByStatus(any())).thenReturn(2L);

            DashboardResponse response = dashboardService.getDashboard(student);

            assertThat(response.totalStudents()).isEqualTo(0L);
            assertThat(response.totalCompanies()).isEqualTo(5L);
        }

        @Test
        @DisplayName("Student dashboard status breakdown reflects personal applications")
        void studentDashboardStatusBreakdown() {
            User student = User.builder().id(4L).role(Role.STUDENT)
                    .department("CSE").className("CSE-A").build();

            when(applicationService.getApplicationsByStudent(eq(4L), any())).thenReturn(
                    new org.springframework.data.domain.PageImpl<>(List.of()));
            when(companyRepository.countByStatus(CompanyStatus.UPCOMING)).thenReturn(3L);

            DashboardResponse response = dashboardService.getDashboard(student);

            assertThat(response.statusBreakdown()).containsEntry("APPLIED", 0L);
            assertThat(response.statusBreakdown()).containsEntry("IN_PROGRESS", 0L);
            assertThat(response.statusBreakdown()).containsEntry("SELECTED", 0L);
            assertThat(response.statusBreakdown()).containsEntry("REJECTED", 0L);
        }

        @Test
        @DisplayName("Student dashboard does not expose college-wide placement data")
        void studentDashboardNoCollegeData() {
            User student = User.builder().id(4L).role(Role.STUDENT)
                    .department("CSE").className("CSE-A").build();

            when(applicationService.getApplicationsByStudent(eq(4L), any())).thenReturn(
                    new org.springframework.data.domain.PageImpl<>(List.of()));
            when(companyRepository.countByStatus(any())).thenReturn(0L);

            DashboardResponse response = dashboardService.getDashboard(student);

            assertThat(response.highestPackageOverall()).isNull();
            assertThat(response.highestPackageInScope()).isNull();
            assertThat(response.departmentWisePlacements()).isEmpty();
            assertThat(response.topCompanies()).isEmpty();
        }
    }
}
