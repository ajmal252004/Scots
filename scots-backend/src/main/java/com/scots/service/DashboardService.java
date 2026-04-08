package com.scots.service;

import com.scots.dto.response.ApplicationResponse;
import com.scots.dto.response.DashboardResponse;
import com.scots.entity.User;
import com.scots.enums.ApplicationStatus;
import com.scots.enums.CompanyStatus;
import com.scots.enums.Role;
import com.scots.repository.ApplicationRepository;
import com.scots.repository.CompanyRepository;
import com.scots.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final ApplicationRepository applicationRepository;
    private final ApplicationService applicationService;

    public DashboardService(UserRepository userRepository,
                            CompanyRepository companyRepository,
                            ApplicationRepository applicationRepository,
                            ApplicationService applicationService) {
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.applicationRepository = applicationRepository;
        this.applicationService = applicationService;
    }

    public DashboardResponse getDashboard(User user) {
        return switch (user.getRole()) {
            case PRINCIPAL -> getPrincipalDashboard();
            case HOD -> getHodDashboard(user.getDepartment());
            case FACULTY -> getFacultyDashboard(user);
            case STUDENT -> getStudentDashboard(user);
            case PLACEMENT_OFFICER -> getPlacementOfficerDashboard();
        };
    }

    private DashboardResponse getPrincipalDashboard() {
        long totalStudents = userRepository.countByRole(Role.STUDENT);
        long totalCompanies = companyRepository.count();
        long totalApplications = applicationRepository.count();
        long totalPlacements = applicationRepository.countDistinctStudentsSelected();
        double placementPercentage = totalStudents > 0 ? (totalPlacements * 100.0 / totalStudents) : 0;

        Map<String, Long> deptPlacements = new HashMap<>();
        for (Object[] row : applicationRepository.findDepartmentWisePlacements()) {
            deptPlacements.put((String) row[0], (Long) row[1]);
        }

        // Highest package stats
        Double highestOverall = applicationRepository.findHighestPackageOverall();
        Map<String, Double> highestByDept = new HashMap<>();
        for (Object[] row : applicationRepository.findHighestPackagePerDepartment()) {
            highestByDept.put((String) row[0], (Double) row[1]);
        }

        List<DashboardResponse.CompanyStatResponse> topCompanies = getTopCompanies();
        Map<String, Long> statusBreakdown = getStatusBreakdown();

        List<ApplicationResponse> recentApps = applicationService
                .getAllApplications(PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "appliedAt")))
                .getContent();

        return new DashboardResponse(totalStudents, totalCompanies, totalApplications,
                totalPlacements, placementPercentage, deptPlacements, Map.of(),
                topCompanies, statusBreakdown, recentApps,
                highestOverall, highestByDept, highestOverall);
    }

    private DashboardResponse getHodDashboard(String department) {
        long totalStudents = userRepository.countByRoleAndDepartment(Role.STUDENT, department);
        long totalCompanies = companyRepository.count();
        long totalApplications = applicationRepository.count();
        long totalPlacements = applicationRepository.countDistinctStudentsSelectedByDepartment(department);
        double placementPercentage = totalStudents > 0 ? (totalPlacements * 100.0 / totalStudents) : 0;

        Double highestInDept = applicationRepository.findHighestPackageByDepartment(department);

        List<DashboardResponse.CompanyStatResponse> topCompanies = getTopCompanies();
        Map<String, Long> statusBreakdown = getStatusBreakdown();

        List<ApplicationResponse> recentApps = applicationService
                .getApplicationsByDepartment(department, PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "appliedAt")))
                .getContent();

        return new DashboardResponse(totalStudents, totalCompanies, totalApplications,
                totalPlacements, placementPercentage, Map.of(), Map.of(),
                topCompanies, statusBreakdown, recentApps,
                null, Map.of(), highestInDept);
    }

    private DashboardResponse getFacultyDashboard(User faculty) {
        String className = faculty.getClassName();
        String department = faculty.getDepartment();

        // Faculty sees stats scoped to their class/mentees
        long totalStudents = className != null
                ? userRepository.findByClassName(className).size()
                : userRepository.countByRoleAndDepartment(Role.STUDENT, department);
        long totalCompanies = companyRepository.count();

        long totalPlacements;
        Double highestInScope;
        if (className != null) {
            totalPlacements = applicationRepository.countDistinctStudentsSelectedByClassName(className);
            highestInScope = applicationRepository.findHighestPackageByClassName(className);
        } else {
            totalPlacements = applicationRepository.countDistinctStudentsSelectedByDepartment(department);
            highestInScope = applicationRepository.findHighestPackageByDepartment(department);
        }

        double placementPercentage = totalStudents > 0 ? (totalPlacements * 100.0 / totalStudents) : 0;
        Map<String, Long> statusBreakdown = getStatusBreakdown();

        List<ApplicationResponse> recentApps = className != null
                ? applicationService.getApplicationsByClassName(className,
                    PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "appliedAt"))).getContent()
                : applicationService.getApplicationsByDepartment(department,
                    PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "appliedAt"))).getContent();

        return new DashboardResponse(totalStudents, totalCompanies, 0,
                totalPlacements, placementPercentage, Map.of(), Map.of(),
                List.of(), statusBreakdown, recentApps,
                null, Map.of(), highestInScope);
    }

    private DashboardResponse getStudentDashboard(User student) {
        long totalCompanies = companyRepository.count();
        long upcomingCompanies = companyRepository.countByStatus(CompanyStatus.UPCOMING);
        List<ApplicationResponse> myApps = applicationService
                .getApplicationsByStudent(student.getId(), PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "appliedAt")))
                .getContent();

        long placed = myApps.stream().filter(a -> a.status() == ApplicationStatus.SELECTED).count();

        Map<String, Long> statusBreakdown = new HashMap<>();
        statusBreakdown.put("APPLIED", myApps.stream().filter(a -> a.status() == ApplicationStatus.APPLIED).count());
        statusBreakdown.put("IN_PROGRESS", myApps.stream().filter(a -> a.status() == ApplicationStatus.IN_PROGRESS).count());
        statusBreakdown.put("SELECTED", placed);
        statusBreakdown.put("REJECTED", myApps.stream().filter(a -> a.status() == ApplicationStatus.REJECTED).count());

        return new DashboardResponse(0, totalCompanies, myApps.size(),
                placed, 0, Map.of(), Map.of(),
                List.of(), statusBreakdown, myApps,
                null, Map.of(), null);
    }

    private DashboardResponse getPlacementOfficerDashboard() {
        long totalStudents = userRepository.countByRole(Role.STUDENT);
        long totalCompanies = companyRepository.count();
        long totalApplications = applicationRepository.count();
        long totalPlacements = applicationRepository.countDistinctStudentsSelected();
        double placementPercentage = totalStudents > 0 ? (totalPlacements * 100.0 / totalStudents) : 0;

        Map<String, Long> deptPlacements = new HashMap<>();
        for (Object[] row : applicationRepository.findDepartmentWisePlacements()) {
            deptPlacements.put((String) row[0], (Long) row[1]);
        }

        Double highestOverall = applicationRepository.findHighestPackageOverall();
        Map<String, Double> highestByDept = new HashMap<>();
        for (Object[] row : applicationRepository.findHighestPackagePerDepartment()) {
            highestByDept.put((String) row[0], (Double) row[1]);
        }

        List<DashboardResponse.CompanyStatResponse> topCompanies = getTopCompanies();
        Map<String, Long> statusBreakdown = getStatusBreakdown();

        List<ApplicationResponse> recentApps = applicationService
                .getAllApplications(PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "appliedAt")))
                .getContent();

        return new DashboardResponse(totalStudents, totalCompanies, totalApplications,
                totalPlacements, placementPercentage, deptPlacements, Map.of(),
                topCompanies, statusBreakdown, recentApps,
                highestOverall, highestByDept, highestOverall);
    }

    private List<DashboardResponse.CompanyStatResponse> getTopCompanies() {
        return applicationRepository.findTopCompaniesBySelections().stream()
                .limit(5)
                .map(row -> new DashboardResponse.CompanyStatResponse(
                        (String) row[0], (Long) row[1], 0L, null
                )).toList();
    }

    private Map<String, Long> getStatusBreakdown() {
        Map<String, Long> breakdown = new HashMap<>();
        for (ApplicationStatus status : ApplicationStatus.values()) {
            breakdown.put(status.name(), applicationRepository.countByStatus(status));
        }
        return breakdown;
    }
}
