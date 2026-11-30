package com.helpinghand.relief.service;

import com.helpinghand.relief.dto.OperationalDtos.ServiceOverviewResponse;
import com.helpinghand.relief.dto.OperationalDtos.ServiceRequestDto;
import com.helpinghand.relief.dto.OperationalDtos.ServiceRequestResponse;
import com.helpinghand.relief.exception.InvalidOperationException;
import com.helpinghand.relief.exception.ResourceNotFoundException;
import com.helpinghand.relief.model.EmergencyContact;
import com.helpinghand.relief.model.ReliefServiceItem;
import com.helpinghand.relief.model.ServiceRequest;
import com.helpinghand.relief.model.enums.ServiceStatus;
import com.helpinghand.relief.repository.EmergencyContactRepository;
import com.helpinghand.relief.repository.ReliefServiceItemRepository;
import com.helpinghand.relief.repository.ServiceRequestRepository;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReliefServiceManager {

    private final ReliefServiceItemRepository serviceRepository;
    private final ServiceRequestRepository requestRepository;
    private final EmergencyContactRepository contactRepository;

    public ReliefServiceManager(
            ReliefServiceItemRepository serviceRepository,
            ServiceRequestRepository requestRepository,
            EmergencyContactRepository contactRepository) {
        this.serviceRepository = serviceRepository;
        this.requestRepository = requestRepository;
        this.contactRepository = contactRepository;
    }

    @Transactional(readOnly = true)
    public List<ServiceOverviewResponse> getAllServicesWithQueues() {
        List<ReliefServiceItem> services = serviceRepository.findAll();
        List<ServiceRequest> allRequests = requestRepository.findAllByOrderByCreatedAtAsc();

        Map<String, Queue<ServiceRequest>> queuesByService = new HashMap<>();
        for (ServiceRequest req : allRequests) {
            String key = normalizeServiceName(req.getServiceName());
            queuesByService.computeIfAbsent(key, k -> new ArrayDeque<>()).offer(req);
        }

        List<ServiceOverviewResponse> result = new ArrayList<>(services.size());
        for (ReliefServiceItem service : services) {
            Queue<ServiceRequest> queue = queuesByService.getOrDefault(
                normalizeServiceName(service.getName()), new ArrayDeque<>()
            );
            ServiceRequest head = queue.peek();
            result.add(new ServiceOverviewResponse(
                service.getId(),
                service.getName(),
                service.getDescription(),
                service.getStatus(),
                service.getBaseRequestCount() + queue.size(),
                head != null ? toRequestResponse(head) : null
            ));
        }
        return result;
    }

    @Transactional
    public ServiceRequestResponse submitServiceRequest(ServiceRequestDto dto) {
        ReliefServiceItem matched = findServiceByNameOrThrow(dto.service());
        if (matched.getStatus() == ServiceStatus.INACTIVE) {
            throw new InvalidOperationException("Service '" + matched.getName() + "' is currently inactive.");
        }

        ServiceRequest request = new ServiceRequest();
        request.setServiceName(matched.getName());
        request.setFullName(dto.fullName().trim());
        request.setEmail(dto.email().trim());
        request.setPhone(dto.phone().trim());
        request.setLocation(dto.location().trim());
        request.setIdType(dto.idType().trim());
        request.setIdNumber(dto.idNumber().trim());
        request.setDob(dto.dob());
        request.setDetails(dto.details().trim());
        request.setStatus("QUEUED");

        return toRequestResponse(requestRepository.save(request));
    }

    @Transactional(readOnly = true)
    public List<ServiceRequestResponse> getAllServiceRequests() {
        return requestRepository.findAllByOrderByCreatedAtAsc().stream()
            .map(this::toRequestResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<EmergencyContact> getAllEmergencyContacts() {
        return contactRepository.findAll();
    }

    private ReliefServiceItem findServiceByNameOrThrow(String rawName) {
        String normalized = normalizeServiceName(rawName);
        return serviceRepository.findAll().stream()
            .filter(s -> normalizeServiceName(s.getName()).equals(normalized))
            .findFirst()
            .orElseThrow(() -> new ResourceNotFoundException("Relief service not found: " + rawName));
    }

    private String normalizeServiceName(String name) {
        if (name == null) {
            return "";
        }
        // Strip leading emoji/symbol characters so "🌊 Flood Report Assistance" and "Flood Report Assistance" match
        return name.replaceAll("^[^\\p{L}\\p{N}]+", "").trim().toLowerCase(Locale.ROOT);
    }

    private ServiceRequestResponse toRequestResponse(ServiceRequest req) {
        return new ServiceRequestResponse(
            req.getId(),
            req.getServiceName(),
            req.getFullName(),
            req.getEmail(),
            req.getPhone(),
            req.getLocation(),
            req.getDetails(),
            req.getStatus(),
            req.getCreatedAt()
        );
    }
}
