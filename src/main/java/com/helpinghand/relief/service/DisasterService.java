package com.helpinghand.relief.service;

import com.helpinghand.relief.dto.DisasterDtos.CreateDisasterRequest;
import com.helpinghand.relief.dto.DisasterDtos.DisasterResponse;
import com.helpinghand.relief.exception.ResourceNotFoundException;
import com.helpinghand.relief.model.Disaster;
import com.helpinghand.relief.model.enums.DisasterStatus;
import com.helpinghand.relief.repository.DisasterRepository;
import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DisasterService {

    private final DisasterRepository disasterRepository;
    private final Map<Long, Disaster> disasterByIdCache = new ConcurrentHashMap<>();

    public DisasterService(DisasterRepository disasterRepository) {
        this.disasterRepository = disasterRepository;
    }

    @PostConstruct
    public void warmCache() {
        disasterByIdCache.clear();
        for (Disaster disaster : disasterRepository.findAll()) {
            disasterByIdCache.put(disaster.getId(), disaster);
        }
    }

    @Transactional
    public DisasterResponse createDisaster(CreateDisasterRequest request) {
        Disaster disaster = new Disaster(
            request.name().trim(),
            request.disasterType(),
            request.location().trim(),
            request.severity(),
            request.affectedPopulation(),
            request.latitude(),
            request.longitude(),
            request.description() != null ? request.description().trim() : ""
        );
        Disaster saved = disasterRepository.save(disaster);
        disasterByIdCache.put(saved.getId(), saved);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<DisasterResponse> getAllDisasters() {
        List<Disaster> all = disasterRepository.findAll();
        syncCache(all);
        return all.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<DisasterResponse> getPrioritizedActiveDisasters() {
        List<Disaster> active = disasterRepository.findByStatus(DisasterStatus.ACTIVE);
        PriorityQueue<Disaster> maxHeap = new PriorityQueue<>(
            Comparator.comparingInt(Disaster::calculateUrgencyScore).reversed()
                .thenComparing(Disaster::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()))
        );
        maxHeap.addAll(active);

        List<DisasterResponse> ordered = new ArrayList<>(maxHeap.size());
        while (!maxHeap.isEmpty()) {
            ordered.add(toResponse(maxHeap.poll()));
        }
        return ordered;
    }

    @Transactional(readOnly = true)
    public Map<String, List<DisasterResponse>> groupDisastersByLocation() {
        Map<String, List<DisasterResponse>> grouped = new HashMap<>();
        for (Disaster disaster : disasterRepository.findAll()) {
            grouped.computeIfAbsent(disaster.getLocation(), k -> new ArrayList<>())
                .add(toResponse(disaster));
        }
        return grouped;
    }

    @Transactional(readOnly = true)
    public DisasterResponse getById(Long id) {
        Disaster cached = disasterByIdCache.get(id);
        if (cached != null) {
            return toResponse(cached);
        }
        Disaster found = disasterRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Disaster not found with id: " + id));
        disasterByIdCache.put(found.getId(), found);
        return toResponse(found);
    }

    @Transactional
    public DisasterResponse updateStatus(Long id, DisasterStatus status) {
        Disaster disaster = disasterRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Disaster not found with id: " + id));
        disaster.setStatus(status);
        Disaster saved = disasterRepository.save(disaster);
        disasterByIdCache.put(saved.getId(), saved);
        return toResponse(saved);
    }

    @Transactional
    public void deleteDisaster(Long id) {
        if (!disasterRepository.existsById(id)) {
            throw new ResourceNotFoundException("Disaster not found with id: " + id);
        }
        disasterRepository.deleteById(id);
        disasterByIdCache.remove(id);
    }

    private void syncCache(List<Disaster> disasters) {
        disasterByIdCache.clear();
        for (Disaster d : disasters) {
            disasterByIdCache.put(d.getId(), d);
        }
    }

    public DisasterResponse toResponse(Disaster disaster) {
        return new DisasterResponse(
            disaster.getId(),
            disaster.getName(),
            disaster.getDisasterType(),
            disaster.getLocation(),
            disaster.getSeverity(),
            disaster.getAffectedPopulation(),
            disaster.getStatus(),
            disaster.calculateUrgencyScore(),
            disaster.getLatitude(),
            disaster.getLongitude(),
            disaster.getDescription(),
            disaster.getCreatedAt()
        );
    }
}
