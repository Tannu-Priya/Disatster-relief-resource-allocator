package com.helpinghand.relief.repository;

import com.helpinghand.relief.model.AllocationRecord;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AllocationRecordRepository extends JpaRepository<AllocationRecord, Long> {
    List<AllocationRecord> findAllByOrderByCreatedAtDesc();
    Optional<AllocationRecord> findTopByRevertedFalseOrderByCreatedAtDesc();
}
