package com.scots.dto.response;

import java.time.LocalDateTime;

public record NotificationResponse(
    Long id,
    String message,
    String type,
    boolean read,
    LocalDateTime createdAt
) {}
