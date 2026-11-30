package com.helpinghand.relief.controller;

import com.helpinghand.relief.dto.OperationalDtos.ServiceOverviewResponse;
import com.helpinghand.relief.dto.OperationalDtos.ServiceRequestDto;
import com.helpinghand.relief.dto.OperationalDtos.ServiceRequestResponse;
import com.helpinghand.relief.service.ReliefServiceManager;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/services")
public class ReliefServiceController {

    private final ReliefServiceManager serviceManager;

    public ReliefServiceController(ReliefServiceManager serviceManager) {
        this.serviceManager = serviceManager;
    }

    @GetMapping
    public List<ServiceOverviewResponse> getAllServices() {
        return serviceManager.getAllServicesWithQueues();
    }

    @GetMapping("/requests")
    public List<ServiceRequestResponse> getServiceRequests() {
        return serviceManager.getAllServiceRequests();
    }

    @PostMapping("/requests")
    public ResponseEntity<ServiceRequestResponse> submitServiceRequest(
            @Valid @RequestBody ServiceRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(serviceManager.submitServiceRequest(request));
    }
}
