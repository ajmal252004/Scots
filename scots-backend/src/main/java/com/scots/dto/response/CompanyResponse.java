package com.scots.dto.response;

import com.scots.enums.CompanyStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record CompanyResponse(
    Long id,
    String name,
    String roleOffered,
    Double packageLpa,
    String eligibilityCriteria,
    LocalDate visitDate,
    CompanyStatus status,
    List<RoundResponse> rounds,
    int totalApplications,
    LocalDateTime createdAt
) {}
