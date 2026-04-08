package com.scots.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record RoundRequest(
    @NotBlank(message = "Round name is required")
    String roundName,

    @NotNull(message = "Round order is required")
    Integer roundOrder,

    String description,

    LocalDateTime scheduledAt
) {}
