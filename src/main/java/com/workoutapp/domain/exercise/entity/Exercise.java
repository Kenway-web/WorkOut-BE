package com.workoutapp.domain.exercise.entity;

import com.workoutapp.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "exercises")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Exercise extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "category_id")
    private UUID categoryId;

    @Column(name = "primary_muscle_group_id")
    private UUID primaryMuscleGroupId;

    @Column(name = "equipment_type_id")
    private UUID equipmentTypeId;

    @Column(columnDefinition = "TEXT")
    private String instructions;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "video_url", length = 500)
    private String videoUrl;

    @Column(name = "is_custom", nullable = false)
    private Boolean isCustom = false;

    @Column(name = "created_by_user_id")
    private UUID createdByUserId;
}


