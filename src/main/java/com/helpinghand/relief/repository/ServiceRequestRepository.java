package com.helpinghand.relief.repository;

import com.helpinghand.relief.model.ServiceRequest;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {
    List<ServiceRequest> findAllByOrderByCreatedAtAsc();
    List<ServiceRequest> findByServiceNameIgnoreCaseOrderByCreatedAtAsc(String serviceName);
}
