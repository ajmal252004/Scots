package com.scots.dto.request;

import com.scots.enums.ApplicationStatus;
import com.scots.enums.RoundResult;

public record ApplicationUpdateRequest(
    ApplicationStatus status,
    Long currentRoundId,
    Long roundId,
    RoundResult roundResult,
    String remarks
) {}
