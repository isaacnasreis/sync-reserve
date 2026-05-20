package com.syncreserve.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Login request payload")
public record LoginRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @Schema(description = "User email", example = "employee@company.com")
        String email,

        @NotBlank(message = "Password is required")
        @Schema(description = "User password", example = "strongPassword123")
        String password
) {}