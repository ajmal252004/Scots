package com.scots.dto.response;

import java.util.List;
import java.util.Map;

public record DashboardResponse(
    // Common stats
    long totalStudents,
    long totalCompanies,
    long totalApplications,
    long totalPlacements,
    double placementPercentage,

    // Department-wise stats (Principal/HOD)
    Map<String, Long> departmentWisePlacements,
    Map<String, Long> departmentWiseStudents,

    // Company stats
    List<CompanyStatResponse> topCompanies,

    // Status breakdown
    Map<String, Long> statusBreakdown,

    // Recent activities
    List<ApplicationResponse> recentApplications,

    // Highest package stats
    Double highestPackageOverall,
    Map<String, Double> highestPackageByDepartment,
    Double highestPackageInScope
) {
    public record CompanyStatResponse(
        String companyName,
        long totalApplications,
        long selected,
        Double packageLpa
    ) {}
}
