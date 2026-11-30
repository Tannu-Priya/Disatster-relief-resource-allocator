package com.helpinghand.relief.repository;

import com.helpinghand.relief.model.ReliefUser;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReliefUserRepository extends JpaRepository<ReliefUser, Long> {
    Optional<ReliefUser> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
}
