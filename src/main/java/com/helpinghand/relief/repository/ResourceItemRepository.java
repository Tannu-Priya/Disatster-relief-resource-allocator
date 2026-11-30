package com.helpinghand.relief.repository;

import com.helpinghand.relief.model.ResourceItem;
import com.helpinghand.relief.model.enums.ResourceCategory;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResourceItemRepository extends JpaRepository<ResourceItem, Long> {
    Optional<ResourceItem> findByNameIgnoreCase(String name);
    List<ResourceItem> findByCategory(ResourceCategory category);
}
