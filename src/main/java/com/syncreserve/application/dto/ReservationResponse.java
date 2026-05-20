package com.syncreserve.application.dto;

import com.syncreserve.domain.model.ReservationStatus;

import java.time.LocalDateTime;

public record ReservationResponse(
        Long id,
        Long userId,
        String userName,
        Long resourceId,
        String resourceName,
        String resourceCategory,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String description,
        ReservationStatus status,
        LocalDateTime createdAt
) {}