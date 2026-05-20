package com.syncreserve.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Schema(description = "Request payload for creating a reservation")
public record ReservationRequest(
        @NotNull(message = "Resource ID is required")
        @Schema(description = "Resource ID to reserve", example = "1")
        Long resourceId,

        @NotNull(message = "Start time is required")
        @Future(message = "Start time must be in the future")
        @Schema(description = "Reservation start time", example = "2025-06-01T09:00:00")
        LocalDateTime startTime,

        @NotNull(message = "End time is required")
        @Future(message = "End time must be in the future")
        @Schema(description = "Reservation end time", example = "2025-06-01T10:00:00")
        LocalDateTime endTime,

        @Schema(description = "Reservation description", example = "Sprint planning meeting")
        String description
) {}