package com.workoutapp.domain.goals.service;

import com.workoutapp.domain.goals.entity.Streak;
import com.workoutapp.domain.goals.repository.StreakRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StreakService {

    private final StreakRepository streakRepository;

    @Transactional
    public Streak updateStreak(UUID userId, String streakType) {
        Streak streak = streakRepository.findByUserIdAndStreakType(userId, streakType)
                .orElse(new Streak());

        LocalDate today = LocalDate.now();
        
        if (streak.getLastActivityDate() == null) {
            // First time
            streak.setUserId(userId);
            streak.setStreakType(streakType);
            streak.setCurrentCount(1);
            streak.setLongestCount(1);
            streak.setLastActivityDate(today);
        } else if (streak.getLastActivityDate().equals(today.minusDays(1))) {
            // Consecutive day
            streak.setCurrentCount(streak.getCurrentCount() + 1);
            streak.setLastActivityDate(today);
            if (streak.getCurrentCount() > streak.getLongestCount()) {
                streak.setLongestCount(streak.getCurrentCount());
            }
        } else if (!streak.getLastActivityDate().equals(today)) {
            // Streak broken or new streak
            streak.setCurrentCount(1);
            streak.setLastActivityDate(today);
        }

        return streakRepository.save(streak);
    }

    @Transactional(readOnly = true)
    public List<Streak> getUserStreaks(UUID userId) {
        return streakRepository.findByUserId(userId);
    }
}


