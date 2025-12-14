package com.workoutapp.domain.analytics.service;

import com.workoutapp.domain.analytics.entity.AnalyticsEvent;
import com.workoutapp.domain.analytics.repository.AnalyticsEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final AnalyticsEventRepository eventRepository;

    @Transactional
    public AnalyticsEvent trackEvent(AnalyticsEvent event) {
        return eventRepository.save(event);
    }
}


