package com.helpinghand.relief.repository;

import com.helpinghand.relief.model.ResourceRequest;
import com.helpinghand.relief.model.enums.RequestStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResourceRequestRepository extends JpaRepository<ResourceRequest, Long> {
    List<ResourceRequest> findByStatusInOrderByUrgencyScoreDescCreatedAtAsc(List<RequestStatus> statuses);
    List<ResourceRequest> findAllByOrderByUrgencyScoreDescCreatedAtAsc();
    List<ResourceRequest> findByResourceNameIgnoreCase(String resourceName);
}
