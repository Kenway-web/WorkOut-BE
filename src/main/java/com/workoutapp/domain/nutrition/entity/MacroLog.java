package com.workoutapp.domain.nutrition.entity;

import com.workoutapp.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "macro_logs", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "logged_date"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MacroLog extends BaseEntity {

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "logged_date", nullable = false)
    private LocalDate loggedDate;

    @Column(nullable = false)
    private Integer calories = 0;

    @Column(name = "protein_g", nullable = false, precision = 6, scale = 2)
    private java.math.BigDecimal proteinG = java.math.BigDecimal.ZERO;

    @Column(name = "carbs_g", nullable = false, precision = 6, scale = 2)
    private java.math.BigDecimal carbsG = java.math.BigDecimal.ZERO;

    @Column(name = "fats_g", nullable = false, precision = 6, scale = 2)
    private java.math.BigDecimal fatsG = java.math.BigDecimal.ZERO;

    @Column(name = "fiber_g", nullable = false, precision = 6, scale = 2)
    private java.math.BigDecimal fiberG = java.math.BigDecimal.ZERO;

    @Column(columnDefinition = "TEXT")
    private String notes;
}


