package com.workoutapp.api.v1.programs;

import com.workoutapp.common.api.ApiVersion;
import com.workoutapp.common.security.RoleBasedAccessControl;
import com.workoutapp.domain.program.entity.Program;
import com.workoutapp.domain.program.service.ProgramService;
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
@RequestMapping("/programs")
@ApiVersion("v1")
@Tag(name = "Programs", description = "Workout program management endpoints")
@RequiredArgsConstructor
public class ProgramController {

    private final ProgramService programService;
    private final RoleBasedAccessControl rbac;

    @GetMapping
    @Operation(summary = "Get public programs")
    public ResponseEntity<Page<Program>> getPublicPrograms(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(programService.getPublicPrograms(pageable));
    }

    @GetMapping("/my")
    @Operation(summary = "Get my programs", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Page<Program>> getMyPrograms(
            @PageableDefault(size = 20) Pageable pageable) {
        UUID userId = rbac.getCurrentUserId();
        return ResponseEntity.ok(programService.getUserPrograms(userId, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get program by ID")
    public ResponseEntity<Program> getProgramById(@PathVariable UUID id) {
        return ResponseEntity.ok(programService.getProgramById(id));
    }

    @PostMapping
    @Operation(summary = "Create program", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Program> createProgram(@RequestBody Program program) {
        program.setCreatedByUserId(rbac.getCurrentUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(programService.createProgram(program));
    }
}


