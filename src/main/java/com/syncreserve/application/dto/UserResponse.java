package com.syncreserve.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "User profile response")
public record UserResponse(
        Long id,
        String name,
        String email,
        String role,
        boolean active
) {}