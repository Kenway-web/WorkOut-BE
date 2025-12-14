package com.workoutapp.domain.session.service;

import com.workoutapp.common.exception.ResourceNotFoundException;
import com.workoutapp.domain.session.entity.WorkoutSession;
import com.workoutapp.domain.session.repository.WorkoutSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WorkoutSessionService {

    private final WorkoutSessionRepository sessionRepository;

    @Transactional
    public WorkoutSession createSession(WorkoutSession session) {
        if (session.getStartedAt() == null) {
            session.setStartedAt(Instant.now());
        }
        return sessionRepository.save(session);
    }

    @Transactional
    public WorkoutSession completeSession(UUID sessionId) {
        WorkoutSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("WorkoutSession", sessionId));
        
        session.setCompletedAt(Instant.now());
        if (session.getStartedAt() != null) {
            long duration = session.getCompletedAt().getEpochSecond() - session.getStartedAt().getEpochSecond();
            session.setDurationSeconds((int) duration);
        }
        
        return sessionRepository.save(session);
    }

    @Transactional(readOnly = true)
    public Page<WorkoutSession> getUserSessions(UUID userId, Pageable pageable) {
        return sessionRepository.findByUserIdOrderByStartedAtDesc(userId, pageable);
    }

    @Transactional(readOnly = true)
    public WorkoutSession getSessionById(UUID id) {
        return sessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("WorkoutSession", id));
    }
}


