package com.workoutapp.domain.exercise.service;

import com.workoutapp.common.exception.ResourceNotFoundException;
import com.workoutapp.domain.exercise.entity.Exercise;
import com.workoutapp.domain.exercise.repository.ExerciseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExerciseService {

    private final ExerciseRepository exerciseRepository;

    @Transactional(readOnly = true)
    public Page<Exercise> getAllExercises(Pageable pageable) {
        return exerciseRepository.findByIsCustomFalse(pageable);
    }

    @Transactional(readOnly = true)
    public Exercise getExerciseById(UUID id) {
        return exerciseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exercise", id));
    }

    @Transactional(readOnly = true)
    public Page<Exercise> searchExercises(UUID categoryId, UUID muscleGroupId, UUID equipmentId, String name, Pageable pageable) {
        return exerciseRepository.searchExercises(categoryId, muscleGroupId, equipmentId, name, pageable);
    }
}


