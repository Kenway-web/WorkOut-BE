package com.workoutapp.api.v1.exercises;

import com.workoutapp.common.api.ApiVersion;
import com.workoutapp.domain.exercise.entity.Exercise;
import com.workoutapp.domain.exercise.service.ExerciseService;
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
@RequestMapping("/exercises")
@ApiVersion("v1")
@Tag(name = "Exercises", description = "Exercise catalog endpoints")
@RequiredArgsConstructor
public class ExerciseController {

    private final ExerciseService exerciseService;

    @GetMapping
    @Operation(summary = "Get all exercises")
    public ResponseEntity<Page<Exercise>> getAllExercises(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(exerciseService.getAllExercises(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get exercise by ID")
    public ResponseEntity<Exercise> getExerciseById(@PathVariable UUID id) {
        return ResponseEntity.ok(exerciseService.getExerciseById(id));
    }

    @GetMapping("/search")
    @Operation(summary = "Search exercises")
    public ResponseEntity<Page<Exercise>> searchExercises(
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) UUID muscleGroupId,
            @RequestParam(required = false) UUID equipmentId,
            @RequestParam(required = false) String name,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(exerciseService.searchExercises(
                categoryId, muscleGroupId, equipmentId, name, pageable));
    }
}


