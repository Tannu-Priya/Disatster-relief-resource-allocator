package com.helpinghand.relief.controller;

import com.helpinghand.relief.dto.AllocationDtos.GreedyDistributionRequest;
import com.helpinghand.relief.dto.AllocationDtos.GreedyDistributionResponse;
import com.helpinghand.relief.dto.AllocationDtos.PriorityDispatchResult;
import com.helpinghand.relief.dto.AllocationDtos.ResourceRequestResponse;
import com.helpinghand.relief.dto.AllocationDtos.SubmitResourceRequest;
import com.helpinghand.relief.dto.AllocationDtos.VictimAllocationCalculationRequest;
import com.helpinghand.relief.dto.AllocationDtos.VictimAllocationCalculationResponse;
import com.helpinghand.relief.model.AllocationRecord;
import com.helpinghand.relief.service.AllocationService;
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
@RequestMapping("/api/allocations")
public class AllocationController {

    private final AllocationService allocationService;

    public AllocationController(AllocationService allocationService) {
        this.allocationService = allocationService;
    }

    @PostMapping("/requests")
    public ResponseEntity<ResourceRequestResponse> submitRequest(
            @Valid @RequestBody SubmitResourceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(allocationService.submitResourceRequest(request));
    }

    @GetMapping("/requests")
    public List<ResourceRequestResponse> getPrioritizedRequests() {
        return allocationService.getPrioritizedRequests();
    }

    @PostMapping("/priority-dispatch")
    public PriorityDispatchResult dispatchByPriorityQueue() {
        return allocationService.dispatchByPriorityQueue();
    }

    @PostMapping("/greedy-distribute")
    public GreedyDistributionResponse distributeGreedily(
            @Valid @RequestBody GreedyDistributionRequest request) {
        return allocationService.distributeGreedily(request);
    }

    @PostMapping("/calculate")
    public ResponseEntity<VictimAllocationCalculationResponse> calculateVictimAllocation(
            @Valid @RequestBody VictimAllocationCalculationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(allocationService.calculateVictimAllocation(request));
    }

    @PostMapping("/undo")
    public AllocationRecord undoLastAllocation() {
        return allocationService.undoLastAllocation();
    }

    @GetMapping("/history")
    public List<AllocationRecord> getHistory() {
        return allocationService.getAllocationHistory();
    }
}
