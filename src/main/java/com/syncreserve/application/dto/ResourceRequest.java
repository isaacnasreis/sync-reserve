package com.syncreserve.application.dto;

import com.syncreserve.domain.model.ResourceCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Request payload for creating/updating a resource")
public record ResourceRequest(
        @NotBlank(message = "Name is required")
        @Size(min = 3, max = 150, message = "Name must be between 3 and 150 characters")
        @Schema(description = "Resource name", example = "Meeting Room A")
        String name,

        @Size(max = 500, message = "Description must not exceed 500 characters")
        @Schema(description = "Resource description", example = "Main conference room with video conferencing")
        String description,

        @NotNull(message = "Category is required")
        @Schema(description = "Resource category", example = "MEETING_ROOM")
        ResourceCategory category,

        @NotBlank(message = "Location is required")
        @Size(max = 50)
        @Schema(description = "Resource location", example = "3rd Floor, Building A")
        String location,

        @Positive(message = "Capacity must be positive")
        @Schema(description = "Resource capacity", example = "10")
        Integer capacity
) {}