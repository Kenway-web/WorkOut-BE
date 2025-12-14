package com.workoutapp.api.v1.nutrition;

import com.workoutapp.common.api.ApiVersion;
import com.workoutapp.common.security.RoleBasedAccessControl;
import com.workoutapp.domain.nutrition.entity.MacroLog;
import com.workoutapp.domain.nutrition.service.NutritionService;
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

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/nutrition")
@ApiVersion("v1")
@Tag(name = "Nutrition", description = "Nutrition tracking endpoints")
@RequiredArgsConstructor
public class NutritionController {

    private final NutritionService nutritionService;
    private final RoleBasedAccessControl rbac;

    @PostMapping("/macros")
    @Operation(summary = "Log macros", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<MacroLog> logMacros(@RequestBody MacroLog macroLog) {
        macroLog.setUserId(rbac.getCurrentUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(nutritionService.logMacros(macroLog));
    }

    @GetMapping("/macros/my")
    @Operation(summary = "Get my macro logs", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Page<MacroLog>> getMyMacroLogs(
            @PageableDefault(size = 20) Pageable pageable) {
        UUID userId = rbac.getCurrentUserId();
        return ResponseEntity.ok(nutritionService.getUserMacroLogs(userId, pageable));
    }

    @GetMapping("/macros/date/{date}")
    @Operation(summary = "Get macro log by date", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<MacroLog> getMacroLogByDate(@PathVariable LocalDate date) {
        UUID userId = rbac.getCurrentUserId();
        MacroLog log = nutritionService.getMacroLogByDate(userId, date);
        return log != null ? ResponseEntity.ok(log) : ResponseEntity.notFound().build();
    }
}


