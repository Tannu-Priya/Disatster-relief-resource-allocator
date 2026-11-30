package com.helpinghand.relief.repository;

import com.helpinghand.relief.model.Disaster;
import com.helpinghand.relief.model.enums.DisasterStatus;
import com.helpinghand.relief.model.enums.DisasterType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DisasterRepository extends JpaRepository<Disaster, Long> {
    List<Disaster> findByStatus(DisasterStatus status);
    List<Disaster> findByDisasterType(DisasterType disasterType);
    List<Disaster> findByLocationIgnoreCaseContaining(String location);
}
