package com.devpulse.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String email,
        String role
) {}
