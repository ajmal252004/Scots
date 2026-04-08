package com.scots.dto.request;

import com.scots.enums.CompanyStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record CompanyRequest(
    @NotBlank(message = "Company name is required")
    String name,

    String roleOffered,

    @Positive(message = "Package must be positive")
    Double packageLpa,

    String eligibilityCriteria,

    LocalDate visitDate,

    CompanyStatus status
) {}
