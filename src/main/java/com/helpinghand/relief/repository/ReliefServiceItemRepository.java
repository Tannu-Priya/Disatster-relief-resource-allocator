package com.helpinghand.relief.repository;

import com.helpinghand.relief.model.ReliefServiceItem;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReliefServiceItemRepository extends JpaRepository<ReliefServiceItem, Long> {
    Optional<ReliefServiceItem> findByNameIgnoreCase(String name);
}
