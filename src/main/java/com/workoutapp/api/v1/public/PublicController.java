package com.workoutapp.api.v1.public;

import com.workoutapp.common.api.ApiVersion;
import com.workoutapp.domain.exercise.entity.Exercise;
import com.workoutapp.domain.exercise.service.ExerciseService;
import com.workoutapp.domain.program.entity.Program;
import com.workoutapp.domain.program.service.ProgramService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/public")
@ApiVersion("v1")
@Tag(name = "Public APIs", description = "Public endpoints (no authentication required)")
@RequiredArgsConstructor
public class PublicController {

    private final ExerciseService exerciseService;
    private final ProgramService programService;

    @GetMapping("/exercises")
    @Operation(summary = "Get public exercise catalog")
    public ResponseEntity<Page<Exercise>> getPublicExercises(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(exerciseService.getAllExercises(pageable));
    }

    @GetMapping("/exercises/{id}")
    @Operation(summary = "Get exercise by ID (public)")
    public ResponseEntity<Exercise> getPublicExercise(@PathVariable UUID id) {
        return ResponseEntity.ok(exerciseService.getExerciseById(id));
    }

    @GetMapping("/programs")
    @Operation(summary = "Get public programs")
    public ResponseEntity<Page<Program>> getPublicPrograms(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(programService.getPublicPrograms(pageable));
    }

    @GetMapping("/programs/{id}")
    @Operation(summary = "Get program by ID (public)")
    public ResponseEntity<Program> getPublicProgram(@PathVariable UUID id) {
        return ResponseEntity.ok(programService.getProgramById(id));
    }
}


