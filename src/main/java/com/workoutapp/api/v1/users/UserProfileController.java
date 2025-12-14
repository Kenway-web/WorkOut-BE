package com.workoutapp.api.v1.users;

import com.workoutapp.common.api.ApiVersion;
import com.workoutapp.common.security.RoleBasedAccessControl;
import com.workoutapp.domain.profile.dto.UserProfileRequest;
import com.workoutapp.domain.profile.dto.UserProfileResponse;
import com.workoutapp.domain.profile.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/users/{userId}/profile")
@ApiVersion("v1")
@Tag(name = "User Profile", description = "User profile management endpoints")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserProfileService profileService;
    private final RoleBasedAccessControl rbac;

    @GetMapping
    @Operation(summary = "Get user profile", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<UserProfileResponse> getProfile(@PathVariable UUID userId) {
        if (!rbac.isCurrentUserOrAdmin(userId)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(profileService.getProfile(userId));
    }

    @PutMapping
    @Operation(summary = "Update user profile", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<UserProfileResponse> updateProfile(
            @PathVariable UUID userId,
            @Valid @RequestBody UserProfileRequest request) {
        if (!rbac.isCurrentUserOrAdmin(userId)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(profileService.createOrUpdateProfile(userId, request));
    }
}


