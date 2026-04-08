package com.scots.dto.response;

import com.scots.enums.ApplicationStatus;
import java.time.LocalDateTime;
import java.util.List;

public record ApplicationResponse(
    Long id,
    Long studentId,
    String studentName,
    String studentDepartment,
    String studentClassName,
    Long companyId,
    String companyName,
    ApplicationStatus status,
    String currentRoundName,
    List<ApplicationRoundResponse> rounds,
    LocalDateTime appliedAt
) {}
