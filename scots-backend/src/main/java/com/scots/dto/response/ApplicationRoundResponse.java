package com.scots.dto.response;

import com.scots.enums.RoundResult;
import java.time.LocalDateTime;

public record ApplicationRoundResponse(
    Long id,
    Long roundId,
    String roundName,
    Integer roundOrder,
    RoundResult result,
    String remarks,
    LocalDateTime evaluatedAt
) {}
