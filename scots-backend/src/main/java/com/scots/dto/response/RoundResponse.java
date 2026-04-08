package com.scots.dto.response;

import java.time.LocalDateTime;

public record RoundResponse(
    Long id,
    String roundName,
    Integer roundOrder,
    String description,
    LocalDateTime scheduledAt
) {}
