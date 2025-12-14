package com.workoutapp.domain.goals.entity;

import com.workoutapp.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "streaks", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "streak_type"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Streak extends BaseEntity {

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "streak_type", nullable = false)
    private String streakType;

    @Column(name = "current_count", nullable = false)
    private Integer currentCount = 0;

    @Column(name = "longest_count", nullable = false)
    private Integer longestCount = 0;

    @Column(name = "last_activity_date")
    private LocalDate lastActivityDate;
}


