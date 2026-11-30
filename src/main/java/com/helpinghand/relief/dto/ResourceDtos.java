package com.helpinghand.relief.dto;

import com.helpinghand.relief.model.enums.ResourceCategory;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class ResourceDtos {
    private ResourceDtos() {}

    public record CreateResourceRequest(
        @NotBlank(message = "Resource name is required")
        @Size(max = 120, message = "Resource name must be at most 120 characters")
        String name,

        @NotNull(message = "Category is required")
        ResourceCategory category,

        @NotBlank(message = "Description is required")
        @Size(max = 500, message = "Description must be at most 500 characters")
        String description,

        @Min(value = 1, message = "Total capacity must be at least 1")
        int totalCapacity,

        @Min(value = 0, message = "Available quantity cannot be negative")
        int availableQuantity,

        @NotBlank(message = "Unit is required")
        String unit,

        @Min(value = 1, message = "Priority weight must be at least 1")
        int priorityWeight,

        @NotBlank(message = "Location hub is required")
        String locationHub
    ) {}

    public record RestockResourceRequest(
        @Min(value = 1, message = "Restock quantity must be at least 1")
        int quantity
    ) {}

    public record ResourceResponse(
        Long id,
        String name,
        ResourceCategory category,
        String description,
        int totalCapacity,
        int availableQuantity,
        int availabilityPercentage,
        String unit,
        int priorityWeight,
        String locationHub
    ) {}
}
