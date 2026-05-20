package com.syncreserve.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Refresh token request payload")
public record RefreshTokenRequest(
        @NotBlank(message = "Refresh token is required")
        @Schema(description = "Refresh token", example = "eyJhbGciOiJIUzI1NiIs...")
        String refreshToken
) {}