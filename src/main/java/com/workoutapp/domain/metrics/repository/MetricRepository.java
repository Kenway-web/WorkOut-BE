package com.workoutapp.domain.metrics.repository;

import com.workoutapp.domain.metrics.entity.Metric;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface MetricRepository extends JpaRepository<Metric, UUID> {
    Page<Metric> findByUserIdOrderByRecordedAtDesc(UUID userId, Pageable pageable);
    List<Metric> findByUserIdAndMetricTypeIdAndRecordedAtBetween(
            UUID userId, UUID metricTypeId, Instant start, Instant end);
}


