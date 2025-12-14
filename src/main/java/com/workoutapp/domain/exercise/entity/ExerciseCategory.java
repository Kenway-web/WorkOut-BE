package com.workoutapp.domain.exercise.entity;

import com.workoutapp.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "exercise_categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ExerciseCategory extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;
}


