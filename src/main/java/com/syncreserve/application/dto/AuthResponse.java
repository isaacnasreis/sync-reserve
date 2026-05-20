package com.syncreserve.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Authentication response with tokens")
public record AuthResponse(
        @Schema(description = "Access token", example = "eyJhbGciOiJIUzI1NiIs...")
        String accessToken,

        @Schema(description = "Refresh token", example = "eyJhbGciOiJIUzI1NiIs...")
        String refreshToken,

        @Schema(description = "Token type", example = "Bearer")
        String tokenType,

        @Schema(description = "User email", example = "employee@company.com")
        String email,

        @Schema(description = "User role", example = "EMPLOYEE")
        String role
) {
    public AuthResponse(String accessToken, String refreshToken, String email, String role) {
        this(accessToken, refreshToken, "Bearer", email, role);
    }
}