package com.workoutapp.domain.goals.repository;

import com.workoutapp.domain.goals.entity.Goal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface GoalRepository extends JpaRepository<Goal, UUID> {
    Page<Goal> findByUserIdOrderByStartDateDesc(UUID userId, Pageable pageable);
    Page<Goal> findByUserIdAndStatus(UUID userId, Goal.Status status, Pageable pageable);
}


