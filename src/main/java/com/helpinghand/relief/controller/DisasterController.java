package com.helpinghand.relief.controller;

import com.helpinghand.relief.dto.DisasterDtos.CreateDisasterRequest;
import com.helpinghand.relief.dto.DisasterDtos.DisasterResponse;
import com.helpinghand.relief.dto.DisasterDtos.UpdateDisasterStatusRequest;
import com.helpinghand.relief.service.DisasterService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/disasters")
public class DisasterController {

    private final DisasterService disasterService;

    public DisasterController(DisasterService disasterService) {
        this.disasterService = disasterService;
    }

    @GetMapping
    public List<DisasterResponse> getAllDisasters() {
        return disasterService.getAllDisasters();
    }

    @GetMapping("/priority-queue")
    public List<DisasterResponse> getPrioritizedActiveDisasters() {
        return disasterService.getPrioritizedActiveDisasters();
    }

    @GetMapping("/by-location")
    public Map<String, List<DisasterResponse>> groupByLocation() {
        return disasterService.groupDisastersByLocation();
    }

    @GetMapping("/{id}")
    public DisasterResponse getById(@PathVariable Long id) {
        return disasterService.getById(id);
    }

    @PostMapping
    public ResponseEntity<DisasterResponse> createDisaster(@Valid @RequestBody CreateDisasterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(disasterService.createDisaster(request));
    }

    @PatchMapping("/{id}/status")
    public DisasterResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDisasterStatusRequest request) {
        return disasterService.updateStatus(id, request.status());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDisaster(@PathVariable Long id) {
        disasterService.deleteDisaster(id);
        return ResponseEntity.noContent().build();
    }
}
