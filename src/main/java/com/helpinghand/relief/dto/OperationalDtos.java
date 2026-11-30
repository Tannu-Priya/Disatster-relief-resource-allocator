package com.helpinghand.relief.dto;

import com.helpinghand.relief.model.enums.ServiceStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class OperationalDtos {
    private OperationalDtos() {}

    public record ServiceRequestDto(
        @NotBlank(message = "Service name is required")
        String service,

        @NotBlank(message = "Full name is required")
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "Phone number is required")
        String phone,

        @NotBlank(message = "Location is required")
        String location,

        @NotBlank(message = "ID type is required")
        String idType,

        @NotBlank(message = "ID number is required")
        String idNumber,

        @NotNull(message = "Date of birth is required")
        LocalDate dob,

        @NotBlank(message = "Details are required")
        String details
    ) {}

    public record ServiceRequestResponse(
        Long id,
        String service,
        String fullName,
        String email,
        String phone,
        String location,
        String details,
        String status,
        Instant timestamp
    ) {}

    public record ServiceOverviewResponse(
        Long id,
        String name,
        String description,
        ServiceStatus status,
        int totalRequests,
        ServiceRequestResponse nextInQueue
    ) {}

    public record ReliefHubDto(
        String name,
        double latitude,
        double longitude,
        String specialization
    ) {}

    public record RouteEdgeDto(
        String from,
        String to,
        double distanceKm
    ) {}

    public record ShortestRouteRequest(
        @NotBlank(message = "Source node is required")
        String from,

        @NotBlank(message = "Destination node is required")
        String to,

        Map<String, Map<String, Double>> customGraph
    ) {}

    public record ShortestRouteResponse(
        String from,
        String to,
        double totalDistance,
        List<String> path,
        List<RouteEdgeDto> legs,
        List<ReliefHubDto> waypoints
    ) {}

    public record RegisterRequest(
        @NotBlank(message = "First name is required")
        String firstName,

        @NotBlank(message = "Last name is required")
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "Password is required")
        String password
    ) {}

    public record LoginRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "Password is required")
        String password
    ) {}

    public record AuthResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String role,
        String message
    ) {}
}
