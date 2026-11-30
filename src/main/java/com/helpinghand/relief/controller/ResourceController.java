package com.helpinghand.relief.controller;

import com.helpinghand.relief.dto.ResourceDtos.CreateResourceRequest;
import com.helpinghand.relief.dto.ResourceDtos.ResourceResponse;
import com.helpinghand.relief.dto.ResourceDtos.RestockResourceRequest;
import com.helpinghand.relief.model.enums.ResourceCategory;
import com.helpinghand.relief.service.ResourceInventoryService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {

    private final ResourceInventoryService inventoryService;

    public ResourceController(ResourceInventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public List<ResourceResponse> getAllResources() {
        return inventoryService.getAllResources();
    }

    @GetMapping("/search")
    public List<ResourceResponse> searchResources(@RequestParam(required = false) String query) {
        return inventoryService.searchResources(query);
    }

    @GetMapping("/grouped")
    public Map<ResourceCategory, List<ResourceResponse>> getGroupedResources() {
        return inventoryService.getInventoryGroupedByCategory();
    }

    @GetMapping("/{id}")
    public ResourceResponse getById(@PathVariable Long id) {
        return inventoryService.getById(id);
    }

    @PostMapping
    public ResponseEntity<ResourceResponse> createResource(@Valid @RequestBody CreateResourceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryService.createResource(request));
    }

    @PatchMapping("/{id}/restock")
    public ResourceResponse restockResource(
            @PathVariable Long id,
            @Valid @RequestBody RestockResourceRequest request) {
        return inventoryService.restockResource(id, request.quantity());
    }
}
