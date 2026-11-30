package com.helpinghand.relief.service;

import com.helpinghand.relief.dto.ResourceDtos.CreateResourceRequest;
import com.helpinghand.relief.dto.ResourceDtos.ResourceResponse;
import com.helpinghand.relief.exception.DuplicateEntityException;
import com.helpinghand.relief.exception.InvalidOperationException;
import com.helpinghand.relief.exception.ResourceNotFoundException;
import com.helpinghand.relief.model.ResourceItem;
import com.helpinghand.relief.model.enums.ResourceCategory;
import com.helpinghand.relief.repository.ResourceItemRepository;
import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manages relief resource inventory using JPA persistence backed by a {@link ConcurrentHashMap}
 * name index for O(1) lookups and an {@link EnumMap} category index.
 */
@Service
public class ResourceInventoryService {

    private final ResourceItemRepository resourceRepository;
    private final Map<String, ResourceItem> resourceByNameIndex = new ConcurrentHashMap<>();

    public ResourceInventoryService(ResourceItemRepository resourceRepository) {
        this.resourceRepository = resourceRepository;
    }

    @PostConstruct
    public void refreshIndex() {
        resourceByNameIndex.clear();
        for (ResourceItem item : resourceRepository.findAll()) {
            resourceByNameIndex.put(normalizeKey(item.getName()), item);
        }
    }

    @Transactional(readOnly = true)
    public List<ResourceResponse> getAllResources() {
        List<ResourceItem> items = resourceRepository.findAll();
        updateIndex(items);
        return items.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ResourceResponse getById(Long id) {
        ResourceItem item = resourceRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + id));
        return toResponse(item);
    }

    @Transactional(readOnly = true)
    public ResourceItem findEntityByNameOrThrow(String name) {
        String key = normalizeKey(name);
        ResourceItem cached = resourceByNameIndex.get(key);
        if (cached != null) {
            return resourceRepository.findById(cached.getId()).orElse(cached);
        }
        return resourceRepository.findByNameIgnoreCase(name.trim())
            .map(item -> {
                resourceByNameIndex.put(key, item);
                return item;
            })
            .orElseThrow(() -> new ResourceNotFoundException("Resource not found: " + name));
    }

    @Transactional(readOnly = true)
    public List<ResourceResponse> searchResources(String query) {
        List<ResourceItem> all = resourceRepository.findAll();
        updateIndex(all);
        if (query == null || query.isBlank()) {
            return all.stream().map(this::toResponse).toList();
        }
        String needle = query.trim().toLowerCase(Locale.ROOT);
        ResourceItem exact = resourceByNameIndex.get(needle);
        if (exact != null) {
            return List.of(toResponse(exact));
        }
        return all.stream()
            .filter(item -> item.getName().toLowerCase(Locale.ROOT).contains(needle)
                || item.getCategory().name().toLowerCase(Locale.ROOT).contains(needle)
                || item.getLocationHub().toLowerCase(Locale.ROOT).contains(needle))
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public Map<ResourceCategory, List<ResourceResponse>> getInventoryGroupedByCategory() {
        Map<ResourceCategory, List<ResourceResponse>> grouped = new EnumMap<>(ResourceCategory.class);
        for (ResourceItem item : resourceRepository.findAll()) {
            grouped.computeIfAbsent(item.getCategory(), k -> new ArrayList<>())
                .add(toResponse(item));
        }
        return grouped;
    }

    @Transactional
    public ResourceResponse createResource(CreateResourceRequest request) {
        if (request.availableQuantity() > request.totalCapacity()) {
            throw new InvalidOperationException("Available quantity cannot exceed total capacity.");
        }
        String trimmedName = request.name().trim();
        if (resourceRepository.findByNameIgnoreCase(trimmedName).isPresent()) {
            throw new DuplicateEntityException("Resource already exists: " + trimmedName);
        }
        ResourceItem item = new ResourceItem(
            trimmedName,
            request.category(),
            request.description().trim(),
            request.totalCapacity(),
            request.availableQuantity(),
            request.unit().trim(),
            request.priorityWeight(),
            request.locationHub().trim()
        );
        ResourceItem saved = resourceRepository.save(item);
        resourceByNameIndex.put(normalizeKey(saved.getName()), saved);
        return toResponse(saved);
    }

    @Transactional
    public ResourceResponse restockResource(Long id, int quantity) {
        ResourceItem item = resourceRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + id));
        item.restock(quantity);
        ResourceItem saved = resourceRepository.save(item);
        resourceByNameIndex.put(normalizeKey(saved.getName()), saved);
        return toResponse(saved);
    }

    @Transactional
    public ResourceItem saveAndIndex(ResourceItem item) {
        ResourceItem saved = resourceRepository.save(item);
        resourceByNameIndex.put(normalizeKey(saved.getName()), saved);
        return saved;
    }

    private void updateIndex(List<ResourceItem> items) {
        resourceByNameIndex.clear();
        for (ResourceItem item : items) {
            resourceByNameIndex.put(normalizeKey(item.getName()), item);
        }
    }

    private String normalizeKey(String name) {
        return name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
    }

    public ResourceResponse toResponse(ResourceItem item) {
        return new ResourceResponse(
            item.getId(),
            item.getName(),
            item.getCategory(),
            item.getDescription(),
            item.getTotalCapacity(),
            item.getAvailableQuantity(),
            item.getAvailabilityPercentage(),
            item.getUnit(),
            item.getPriorityWeight(),
            item.getLocationHub()
        );
    }
}
