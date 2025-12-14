package com.workoutapp.domain.metrics.service;

import com.workoutapp.domain.metrics.entity.Metric;
import com.workoutapp.domain.metrics.repository.MetricRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MetricService {

    private final MetricRepository metricRepository;

    @Transactional
    public Metric recordMetric(Metric metric) {
        if (metric.getRecordedAt() == null) {
            metric.setRecordedAt(Instant.now());
        }
        return metricRepository.save(metric);
    }

    @Transactional(readOnly = true)
    public Page<Metric> getUserMetrics(UUID userId, Pageable pageable) {
        return metricRepository.findByUserIdOrderByRecordedAtDesc(userId, pageable);
    }

    @Transactional(readOnly = true)
    public List<Metric> getMetricsByType(UUID userId, UUID metricTypeId, Instant start, Instant end) {
        return metricRepository.findByUserIdAndMetricTypeIdAndRecordedAtBetween(
                userId, metricTypeId, start, end);
    }
}


