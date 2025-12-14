package com.workoutapp.api.v1.metrics;

import com.workoutapp.common.api.ApiVersion;
import com.workoutapp.common.security.RoleBasedAccessControl;
import com.workoutapp.domain.metrics.entity.Metric;
import com.workoutapp.domain.metrics.service.MetricService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/metrics")
@ApiVersion("v1")
@Tag(name = "Metrics", description = "Metrics tracking endpoints")
@RequiredArgsConstructor
public class MetricController {

    private final MetricService metricService;
    private final RoleBasedAccessControl rbac;

    @PostMapping
    @Operation(summary = "Record metric", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Metric> recordMetric(@RequestBody Metric metric) {
        metric.setUserId(rbac.getCurrentUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(metricService.recordMetric(metric));
    }

    @GetMapping("/my")
    @Operation(summary = "Get my metrics", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Page<Metric>> getMyMetrics(
            @PageableDefault(size = 20) Pageable pageable) {
        UUID userId = rbac.getCurrentUserId();
        return ResponseEntity.ok(metricService.getUserMetrics(userId, pageable));
    }

    @GetMapping("/type/{metricTypeId}")
    @Operation(summary = "Get metrics by type", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<Metric>> getMetricsByType(
            @PathVariable UUID metricTypeId,
            @RequestParam(required = false) Instant start,
            @RequestParam(required = false) Instant end) {
        UUID userId = rbac.getCurrentUserId();
        if (start == null) start = Instant.now().minusSeconds(86400 * 30); // 30 days ago
        if (end == null) end = Instant.now();
        return ResponseEntity.ok(metricService.getMetricsByType(userId, metricTypeId, start, end));
    }
}


