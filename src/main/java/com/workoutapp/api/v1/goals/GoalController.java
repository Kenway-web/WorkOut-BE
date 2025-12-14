package com.workoutapp.api.v1.goals;

import com.workoutapp.common.api.ApiVersion;
import com.workoutapp.common.security.RoleBasedAccessControl;
import com.workoutapp.domain.goals.entity.Goal;
import com.workoutapp.domain.goals.service.GoalService;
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

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/goals")
@ApiVersion("v1")
@Tag(name = "Goals", description = "Goal and streak management endpoints")
@RequiredArgsConstructor
public class GoalController {

    private final GoalService goalService;
    private final RoleBasedAccessControl rbac;

    @PostMapping
    @Operation(summary = "Create goal", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Goal> createGoal(@RequestBody Goal goal) {
        goal.setUserId(rbac.getCurrentUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(goalService.createGoal(goal));
    }

    @GetMapping("/my")
    @Operation(summary = "Get my goals", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Page<Goal>> getMyGoals(
            @PageableDefault(size = 20) Pageable pageable) {
        UUID userId = rbac.getCurrentUserId();
        return ResponseEntity.ok(goalService.getUserGoals(userId, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get goal by ID", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Goal> getGoalById(@PathVariable UUID id) {
        return ResponseEntity.ok(goalService.getGoalById(id));
    }

    @PostMapping("/{id}/progress")
    @Operation(summary = "Update goal progress", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Goal> updateProgress(
            @PathVariable UUID id,
            @RequestParam BigDecimal progress) {
        return ResponseEntity.ok(goalService.updateGoalProgress(id, progress));
    }
}


