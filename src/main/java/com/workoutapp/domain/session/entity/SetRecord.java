package com.workoutapp.domain.session.entity;

import com.workoutapp.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "set_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SetRecord extends BaseEntity {

    @Column(name = "session_exercise_id", nullable = false)
    private UUID sessionExerciseId;

    @Column(name = "set_number", nullable = false)
    private Integer setNumber;

    @Column
    private Integer reps;

    @Column(name = "weight_kg", precision = 5, scale = 2)
    private java.math.BigDecimal weightKg;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "distance_meters", precision = 8, scale = 2)
    private java.math.BigDecimal distanceMeters;

    @Column(name = "rest_seconds")
    private Integer restSeconds;

    @Column
    private Integer rpe; // Rate of Perceived Exertion (1-10)

    @Column(columnDefinition = "TEXT")
    private String notes;
}


