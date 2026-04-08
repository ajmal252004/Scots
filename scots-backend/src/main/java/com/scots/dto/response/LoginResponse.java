package com.scots.dto.response;

public record LoginResponse(
    String token,
    String username,
    String fullName,
    String role,
    Long userId,
    String department
) {}
