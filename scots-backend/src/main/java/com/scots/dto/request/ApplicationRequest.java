package com.scots.dto.request;

import com.scots.enums.ApplicationStatus;
import com.scots.enums.RoundResult;
import jakarta.validation.constraints.NotNull;

public record ApplicationRequest(
    @NotNull(message = "Company ID is required")
    Long companyId
) {}
