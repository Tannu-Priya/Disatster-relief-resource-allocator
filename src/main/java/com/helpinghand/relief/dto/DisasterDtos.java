package com.helpinghand.relief.dto;

import com.helpinghand.relief.model.enums.DisasterStatus;
import com.helpinghand.relief.model.enums.DisasterType;
import com.helpinghand.relief.model.enums.SeverityLevel;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class DisasterDtos {
    private DisasterDtos() {}

    public record CreateDisasterRequest(
        @NotBlank(message = "Disaster name is required")
        @Size(max = 150, message = "Disaster name must be at most 150 characters")
        String name,

        @NotNull(message = "Disaster type is required")
        DisasterType disasterType,

        @NotBlank(message = "Location is required")
        @Size(max = 150, message = "Location must be at most 150 characters")
        String location,

        @NotNull(message = "Severity level is required")
        SeverityLevel severity,

        @Min(value = 1, message = "Affected population must be at least 1")
        int affectedPopulation,

        Double latitude,
        Double longitude,

        @Size(max = 500, message = "Description must be at most 500 characters")
        String description
    ) {}

    public record UpdateDisasterStatusRequest(
        @NotNull(message = "Status is required")
        DisasterStatus status
    ) {}

    public record DisasterResponse(
        Long id,
        String name,
        DisasterType disasterType,
        String location,
        SeverityLevel severity,
        int affectedPopulation,
        DisasterStatus status,
        int urgencyScore,
        Double latitude,
        Double longitude,
        String description,
        Instant createdAt
    ) {}
}
