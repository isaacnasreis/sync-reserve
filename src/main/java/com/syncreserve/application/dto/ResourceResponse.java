package com.syncreserve.application.dto;

import com.syncreserve.domain.model.ResourceCategory;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Resource response")
public record ResourceResponse(
        Long id,
        String name,
        String description,
        ResourceCategory category,
        String location,
        Integer capacity,
        Boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}