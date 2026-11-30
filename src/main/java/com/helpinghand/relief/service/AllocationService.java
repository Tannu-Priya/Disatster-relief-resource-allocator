package com.helpinghand.relief.service;

import com.helpinghand.relief.dsa.GreedyResourceDistributor;
import com.helpinghand.relief.dsa.GreedyResourceDistributor.GreedyOutcome;
import com.helpinghand.relief.dsa.PriorityAllocationQueue;
import com.helpinghand.relief.dto.AllocationDtos.DispatchItem;
import com.helpinghand.relief.dto.AllocationDtos.GreedyDistributionRequest;
import com.helpinghand.relief.dto.AllocationDtos.GreedyDistributionResponse;
import com.helpinghand.relief.dto.AllocationDtos.PriorityDispatchResult;
import com.helpinghand.relief.dto.AllocationDtos.ResourceRequestResponse;
import com.helpinghand.relief.dto.AllocationDtos.SubmitResourceRequest;
import com.helpinghand.relief.dto.AllocationDtos.VictimAllocationCalculationRequest;
import com.helpinghand.relief.dto.AllocationDtos.VictimAllocationCalculationResponse;
import com.helpinghand.relief.exception.InsufficientResourceException;
import com.helpinghand.relief.exception.InvalidOperationException;
import com.helpinghand.relief.model.AllocationRecord;
import com.helpinghand.relief.model.ResourceItem;
import com.helpinghand.relief.model.ResourceRequest;
import com.helpinghand.relief.model.enums.RequestStatus;
import com.helpinghand.relief.model.enums.SeverityLevel;
import com.helpinghand.relief.repository.AllocationRecordRepository;
import com.helpinghand.relief.repository.ResourceRequestRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AllocationService {

    private static final List<RequestStatus> ACTIVE_QUEUE_STATUSES = List.of(
        RequestStatus.PENDING,
        RequestStatus.PARTIALLY_ALLOCATED
    );

    private final ResourceInventoryService inventoryService;
    private final ResourceRequestRepository requestRepository;
    private final AllocationRecordRepository recordRepository;
    private final GreedyResourceDistributor greedyDistributor;

    public AllocationService(
            ResourceInventoryService inventoryService,
            ResourceRequestRepository requestRepository,
            AllocationRecordRepository recordRepository,
            GreedyResourceDistributor greedyDistributor) {
        this.inventoryService = inventoryService;
        this.requestRepository = requestRepository;
        this.recordRepository = recordRepository;
        this.greedyDistributor = greedyDistributor;
    }

    @Transactional
    public ResourceRequestResponse submitResourceRequest(SubmitResourceRequest dto) {
        ResourceItem resource = inventoryService.findEntityByNameOrThrow(dto.resource());

        if (dto.amount() > resource.getAvailableQuantity()) {
            throw new InsufficientResourceException(
                "Not enough resources present for '%s'. Requested %d %s, but only %d %s available."
                    .formatted(resource.getName(), dto.amount(), resource.getUnit(),
                        resource.getAvailableQuantity(), resource.getUnit())
            );
        }

        SeverityLevel severity = dto.severity() != null ? dto.severity() : inferSeverity(dto.description(), dto.amount());
        int urgencyScore = computeRequestUrgency(severity, dto.amount());

        ResourceRequest entity = new ResourceRequest();
        entity.setRequesterName(dto.name().trim());
        entity.setGovtIdType(dto.govtId().trim());
        entity.setIdNumber(dto.idNumber().trim());
        entity.setRequestDate(dto.date());
        entity.setLocation(dto.location().trim());
        entity.setResourceName(resource.getName());
        entity.setRequestedAmount(dto.amount());
        entity.setAllocatedAmount(0);
        entity.setDescription(dto.description().trim());
        entity.setSeverity(severity);
        entity.setUrgencyScore(urgencyScore);
        entity.setStatus(RequestStatus.PENDING);

        ResourceRequest saved = requestRepository.save(entity);
        return toRequestResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ResourceRequestResponse> getPrioritizedRequests() {
        List<ResourceRequest> all = requestRepository.findAll();
        PriorityAllocationQueue pq = new PriorityAllocationQueue();
        pq.rebuild(all);
        return pq.snapshotOrdered().stream()
            .map(this::toRequestResponse)
            .toList();
    }

    /**
     * Uses Java {@link java.util.PriorityQueue} to serve the highest-priority pending requests
     * and greedily allocates available stock from inventory.
     */
    @Transactional
    public PriorityDispatchResult dispatchByPriorityQueue() {
        List<ResourceRequest> pending = requestRepository.findByStatusInOrderByUrgencyScoreDescCreatedAtAsc(
            ACTIVE_QUEUE_STATUSES
        );

        PriorityAllocationQueue pq = new PriorityAllocationQueue();
        pq.rebuild(pending);

        List<DispatchItem> dispatched = new ArrayList<>();
        int totalAllocated = 0;
        int remainingPending = 0;

        while (!pq.isEmpty()) {
            ResourceRequest req = pq.pollNext().orElseThrow();
            int needed = req.getRemainingAmount();
            if (needed <= 0) {
                req.setStatus(RequestStatus.ALLOCATED);
                requestRepository.save(req);
                continue;
            }

            ResourceItem item = inventoryService.findEntityByNameOrThrow(req.getResourceName());
            int available = item.getAvailableQuantity();
            if (available <= 0) {
                remainingPending++;
                continue;
            }

            int unitsToAllocate = Math.min(available, needed);
            item.allocate(unitsToAllocate);
            inventoryService.saveAndIndex(item);

            req.setAllocatedAmount(req.getAllocatedAmount() + unitsToAllocate);
            req.setStatus(req.getRemainingAmount() == 0
                ? RequestStatus.ALLOCATED
                : RequestStatus.PARTIALLY_ALLOCATED);
            if (req.getRemainingAmount() > 0) {
                remainingPending++;
            }
            requestRepository.save(req);

            AllocationRecord record = new AllocationRecord();
            record.setRequestId(req.getId());
            record.setResourceId(item.getId());
            record.setResourceName(item.getName());
            record.setLocation(req.getLocation());
            record.setVictimsCount(Math.max(1, needed));
            record.setRequestedUnits(needed);
            record.setAllocatedUnits(unitsToAllocate);
            record.setUnitsPerVictim(1);
            record.setRemainderUnits(0);
            record.setStrategy("PRIORITY_QUEUE_GREEDY");
            recordRepository.save(record);

            totalAllocated += unitsToAllocate;
            dispatched.add(new DispatchItem(
                req.getId(),
                req.getRequesterName(),
                req.getLocation(),
                req.getResourceName(),
                req.getSeverity(),
                req.getUrgencyScore(),
                needed,
                unitsToAllocate,
                req.getStatus()
            ));
        }

        return new PriorityDispatchResult(dispatched.size(), totalAllocated, dispatched, remainingPending);
    }

    /**
     * Applies Greedy Algorithm across competing disaster zones using live resource inventory.
     */
    @Transactional
    public GreedyDistributionResponse distributeGreedily(GreedyDistributionRequest request) {
        ResourceItem item = inventoryService.findEntityByNameOrThrow(request.resourceName());
        int supplyBudget = request.maxSupplyToUse() != null
            ? Math.min(request.maxSupplyToUse(), item.getAvailableQuantity())
            : item.getAvailableQuantity();

        if (supplyBudget <= 0) {
            throw new InsufficientResourceException(
                "No available stock left for resource: " + item.getName()
            );
        }

        GreedyOutcome outcome = greedyDistributor.distributeAcrossZones(supplyBudget, request.zones());
        if (outcome.totalAllocated() > 0) {
            item.allocate(outcome.totalAllocated());
            inventoryService.saveAndIndex(item);

            AllocationRecord record = new AllocationRecord();
            record.setResourceId(item.getId());
            record.setResourceName(item.getName());
            record.setLocation("Multi-Zone (" + outcome.allocations().size() + " zones)");
            record.setVictimsCount(request.zones().stream().mapToInt(z -> z.victimsCount()).sum());
            record.setRequestedUnits(outcome.totalAllocated() + outcome.totalUnfulfilled());
            record.setAllocatedUnits(outcome.totalAllocated());
            record.setUnitsPerVictim(0);
            record.setRemainderUnits(outcome.remainingSupply());
            record.setStrategy("GREEDY_MAX_IMPACT");
            recordRepository.save(record);
        }

        return new GreedyDistributionResponse(
            item.getName(),
            supplyBudget,
            item.getAvailableQuantity(),
            outcome.totalAllocated(),
            outcome.totalUnfulfilled(),
            outcome.allocations()
        );
    }

    @Transactional
    public VictimAllocationCalculationResponse calculateVictimAllocation(VictimAllocationCalculationRequest request) {
        int perVictim = request.resources() / request.victims();
        int remainder = request.resources() % request.victims();
        String targetResource = (request.resourceName() != null && !request.resourceName().isBlank())
            ? request.resourceName().trim()
            : request.disasterType().trim() + " Relief Kit";

        AllocationRecord record = new AllocationRecord();
        record.setResourceName(targetResource);
        record.setLocation(request.location().trim());
        record.setVictimsCount(request.victims());
        record.setRequestedUnits(request.resources());
        record.setAllocatedUnits(request.resources() - remainder);
        record.setUnitsPerVictim(perVictim);
        record.setRemainderUnits(remainder);
        record.setStrategy("EQUAL_DISTRIBUTION");

        AllocationRecord saved = recordRepository.save(record);
        return new VictimAllocationCalculationResponse(
            saved.getId(),
            request.disasterType().trim(),
            saved.getLocation(),
            saved.getResourceName(),
            saved.getVictimsCount(),
            request.resources(),
            saved.getUnitsPerVictim(),
            saved.getRemainderUnits(),
            saved.getStrategy(),
            saved.getCreatedAt()
        );
    }

    @Transactional
    public AllocationRecord undoLastAllocation() {
        AllocationRecord last = recordRepository.findTopByRevertedFalseOrderByCreatedAtDesc()
            .orElseThrow(() -> new InvalidOperationException("No active allocation record available to undo."));

        if (last.getResourceId() != null && last.getAllocatedUnits() > 0) {
            ResourceItem item = inventoryService.findEntityByNameOrThrow(last.getResourceName());
            item.restock(last.getAllocatedUnits());
            inventoryService.saveAndIndex(item);
        }

        if (last.getRequestId() != null) {
            requestRepository.findById(last.getRequestId()).ifPresent(req -> {
                int revertedAmount = Math.max(0, req.getAllocatedAmount() - last.getAllocatedUnits());
                req.setAllocatedAmount(revertedAmount);
                req.setStatus(revertedAmount == 0 ? RequestStatus.PENDING : RequestStatus.PARTIALLY_ALLOCATED);
                requestRepository.save(req);
            });
        }

        last.setReverted(true);
        return recordRepository.save(last);
    }

    @Transactional(readOnly = true)
    public List<AllocationRecord> getAllocationHistory() {
        return recordRepository.findAllByOrderByCreatedAtDesc();
    }

    private SeverityLevel inferSeverity(String description, int amount) {
        String lower = description == null ? "" : description.toLowerCase(Locale.ROOT);
        if (lower.contains("critical") || lower.contains("urgent") || lower.contains("life") || amount >= 80) {
            return SeverityLevel.CRITICAL;
        }
        if (lower.contains("severe") || lower.contains("emergency") || amount >= 40) {
            return SeverityLevel.HIGH;
        }
        if (amount >= 15) {
            return SeverityLevel.MEDIUM;
        }
        return SeverityLevel.LOW;
    }

    private int computeRequestUrgency(SeverityLevel severity, int amount) {
        return severity.getWeight() * 100 + Math.min(amount, 100);
    }

    private ResourceRequestResponse toRequestResponse(ResourceRequest req) {
        return new ResourceRequestResponse(
            req.getId(),
            req.getRequesterName(),
            req.getGovtIdType(),
            req.getIdNumber(),
            req.getRequestDate(),
            req.getLocation(),
            req.getRequestedAmount(),
            req.getAllocatedAmount(),
            req.getRemainingAmount(),
            req.getDescription(),
            req.getResourceName(),
            req.getSeverity(),
            req.getUrgencyScore(),
            req.getStatus(),
            req.getCreatedAt()
        );
    }
}
