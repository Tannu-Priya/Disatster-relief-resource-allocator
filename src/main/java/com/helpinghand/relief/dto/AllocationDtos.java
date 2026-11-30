package com.helpinghand.relief.dto;

import com.helpinghand.relief.model.enums.RequestStatus;
import com.helpinghand.relief.model.enums.SeverityLevel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class AllocationDtos {
    private AllocationDtos() {}

    public record SubmitResourceRequest(
        @NotBlank(message = "Full name is required")
        String name,

        @NotBlank(message = "Government ID type is required")
        String govtId,

        @NotBlank(message = "ID number is required")
        String idNumber,

        @NotNull(message = "Request date is required")
        LocalDate date,

        @NotBlank(message = "Location is required")
        String location,

        @Min(value = 1, message = "Requested amount must be at least 1")
        int amount,

        @NotBlank(message = "Description is required")
        @Size(max = 1000, message = "Description must be at most 1000 characters")
        String description,

        @NotBlank(message = "Resource name is required")
        String resource,

        SeverityLevel severity
    ) {}

    public record ResourceRequestResponse(
        Long id,
        String name,
        String govtId,
        String idNumber,
        LocalDate date,
        String location,
        int amount,
        int allocatedAmount,
        int remainingAmount,
        String description,
        String resource,
        SeverityLevel severity,
        int urgencyScore,
        RequestStatus status,
        Instant createdAt
    ) {}

    public record VictimAllocationCalculationRequest(
        @NotBlank(message = "Disaster type is required")
        String disasterType,

        @NotBlank(message = "Location is required")
        String location,

        @Min(value = 1, message = "Number of victims must be greater than zero")
        int victims,

        @Min(value = 1, message = "Resources must be greater than zero")
        int resources,

        String resourceName
    ) {}

    public record VictimAllocationCalculationResponse(
        Long recordId,
        String disasterType,
        String location,
        String resourceName,
        int victims,
        int totalResources,
        int allocatedPerVictim,
        int leftoverResources,
        String strategy,
        Instant allocatedAt
    ) {}

    public record PriorityDispatchResult(
        int processedRequests,
        int totalUnitsAllocated,
        List<DispatchItem> allocations,
        int remainingPendingRequests
    ) {}

    public record DispatchItem(
        Long requestId,
        String requesterName,
        String location,
        String resourceName,
        SeverityLevel severity,
        int urgencyScore,
        int requestedUnits,
        int allocatedUnits,
        RequestStatus resultingStatus
    ) {}

    public record GreedyZoneDemand(
        @NotBlank(message = "Zone name is required")
        String zoneName,

        @NotNull(message = "Severity is required")
        SeverityLevel severity,

        @Min(value = 1, message = "Victims count must be at least 1")
        int victimsCount,

        @Min(value = 1, message = "Needed units must be at least 1")
        int neededUnits
    ) {}

    public record GreedyDistributionRequest(
        @NotBlank(message = "Resource name is required")
        String resourceName,

        @Min(value = 1, message = "Supply limit must be at least 1")
        Integer maxSupplyToUse,

        @NotEmpty(message = "At least one zone demand is required")
        List<@Valid GreedyZoneDemand> zones
    ) {}

    public record GreedyZoneAllocation(
        String zoneName,
        SeverityLevel severity,
        int victimsCount,
        int neededUnits,
        int allocatedUnits,
        double efficiencyScore,
        boolean fullySatisfied
    ) {}

    public record GreedyDistributionResponse(
        String resourceName,
        int availableSupplyUsed,
        int remainingInventory,
        int totalAllocated,
        int totalUnfulfilled,
        List<GreedyZoneAllocation> allocations
    ) {}
}
