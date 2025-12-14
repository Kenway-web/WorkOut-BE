package com.workoutapp.api.v1.analytics;

import com.workoutapp.common.api.ApiVersion;
import com.workoutapp.common.security.RoleBasedAccessControl;
import com.workoutapp.domain.analytics.entity.AnalyticsEvent;
import com.workoutapp.domain.analytics.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/analytics/events")
@ApiVersion("v1")
@Tag(name = "Analytics", description = "Analytics event tracking endpoints")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final RoleBasedAccessControl rbac;

    @PostMapping
    @Operation(summary = "Track analytics event", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<AnalyticsEvent> trackEvent(
            @RequestBody AnalyticsEvent event,
            HttpServletRequest request) {
        UUID userId = rbac.getCurrentUserId();
        if (userId != null) {
            event.setUserId(userId);
        }
        event.setIpAddress(getClientIpAddress(request));
        event.setUserAgent(request.getHeader("User-Agent"));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(analyticsService.trackEvent(event));
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}


