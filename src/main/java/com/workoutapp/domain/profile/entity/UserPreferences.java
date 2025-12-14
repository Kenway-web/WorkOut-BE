package com.workoutapp.domain.profile.entity;

import com.workoutapp.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "user_preferences")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserPreferences extends BaseEntity {

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Units units = Units.METRIC;

    @Column(nullable = false)
    private String language = "en";

    @Column(name = "timezone")
    private String timezone;

    @Column(name = "notifications_enabled", nullable = false)
    private Boolean notificationsEnabled = true;

    public enum Units {
        METRIC, IMPERIAL
    }
}


