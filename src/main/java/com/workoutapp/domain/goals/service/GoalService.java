package com.workoutapp.domain.goals.service;

import com.workoutapp.common.exception.ResourceNotFoundException;
import com.workoutapp.domain.goals.entity.Goal;
import com.workoutapp.domain.goals.repository.GoalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GoalService {

    private final GoalRepository goalRepository;

    @Transactional
    public Goal createGoal(Goal goal) {
        return goalRepository.save(goal);
    }

    @Transactional(readOnly = true)
    public Page<Goal> getUserGoals(UUID userId, Pageable pageable) {
        return goalRepository.findByUserIdOrderByStartDateDesc(userId, pageable);
    }

    @Transactional(readOnly = true)
    public Goal getGoalById(UUID id) {
        return goalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Goal", id));
    }

    @Transactional
    public Goal updateGoalProgress(UUID goalId, java.math.BigDecimal progress) {
        Goal goal = getGoalById(goalId);
        goal.setCurrentValue(goal.getCurrentValue().add(progress));
        
        if (goal.getTargetValue() != null && 
            goal.getCurrentValue().compareTo(goal.getTargetValue()) >= 0) {
            goal.setStatus(Goal.Status.COMPLETED);
        }
        
        return goalRepository.save(goal);
    }
}


