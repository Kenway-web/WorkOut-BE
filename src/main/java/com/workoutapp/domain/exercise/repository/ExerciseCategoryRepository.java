package com.workoutapp.domain.exercise.repository;

import com.workoutapp.domain.exercise.entity.ExerciseCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ExerciseCategoryRepository extends JpaRepository<ExerciseCategory, UUID> {
}


