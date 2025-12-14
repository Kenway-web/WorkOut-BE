package com.workoutapp.domain.nutrition.repository;

import com.workoutapp.domain.nutrition.entity.MacroLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MacroLogRepository extends JpaRepository<MacroLog, UUID> {
    Optional<MacroLog> findByUserIdAndLoggedDate(UUID userId, LocalDate date);
    Page<MacroLog> findByUserIdOrderByLoggedDateDesc(UUID userId, Pageable pageable);
}


