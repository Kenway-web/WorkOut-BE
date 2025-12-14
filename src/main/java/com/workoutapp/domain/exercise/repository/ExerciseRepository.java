package com.workoutapp.domain.exercise.repository;

import com.workoutapp.domain.exercise.entity.Exercise;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ExerciseRepository extends JpaRepository<Exercise, UUID> {
    Page<Exercise> findByIsCustomFalse(Pageable pageable);
    Page<Exercise> findByCreatedByUserId(UUID userId, Pageable pageable);
    
    @Query("SELECT e FROM Exercise e WHERE " +
           "(:categoryId IS NULL OR e.categoryId = :categoryId) AND " +
           "(:muscleGroupId IS NULL OR e.primaryMuscleGroupId = :muscleGroupId) AND " +
           "(:equipmentId IS NULL OR e.equipmentTypeId = :equipmentId) AND " +
           "(:name IS NULL OR LOWER(e.name) LIKE LOWER(CONCAT('%', :name, '%')))")
    Page<Exercise> searchExercises(
            @Param("categoryId") UUID categoryId,
            @Param("muscleGroupId") UUID muscleGroupId,
            @Param("equipmentId") UUID equipmentId,
            @Param("name") String name,
            Pageable pageable);
}


