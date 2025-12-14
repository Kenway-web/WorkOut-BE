package com.workoutapp.api.v1.sessions;

import com.workoutapp.common.api.ApiVersion;
import com.workoutapp.common.security.RoleBasedAccessControl;
import com.workoutapp.domain.session.entity.WorkoutSession;
import com.workoutapp.domain.session.service.WorkoutSessionService;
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

import java.util.UUID;

@RestController
@RequestMapping("/sessions")
@ApiVersion("v1")
@Tag(name = "Workout Sessions", description = "Workout session management endpoints")
@RequiredArgsConstructor
public class WorkoutSessionController {

    private final WorkoutSessionService sessionService;
    private final RoleBasedAccessControl rbac;

    @PostMapping
    @Operation(summary = "Create workout session", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<WorkoutSession> createSession(@RequestBody WorkoutSession session) {
        session.setUserId(rbac.getCurrentUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sessionService.createSession(session));
    }

    @GetMapping("/my")
    @Operation(summary = "Get my workout sessions", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Page<WorkoutSession>> getMySessions(
            @PageableDefault(size = 20) Pageable pageable) {
        UUID userId = rbac.getCurrentUserId();
        return ResponseEntity.ok(sessionService.getUserSessions(userId, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get session by ID", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<WorkoutSession> getSessionById(@PathVariable UUID id) {
        return ResponseEntity.ok(sessionService.getSessionById(id));
    }

    @PostMapping("/{id}/complete")
    @Operation(summary = "Complete workout session", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<WorkoutSession> completeSession(@PathVariable UUID id) {
        return ResponseEntity.ok(sessionService.completeSession(id));
    }
}


