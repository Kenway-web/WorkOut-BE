package com.workoutapp.api.v1.admin;

import com.workoutapp.common.api.ApiVersion;
import com.workoutapp.common.security.RoleBasedAccessControl;
import com.workoutapp.domain.admin.entity.AdminAction;
import com.workoutapp.domain.admin.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/admin")
@ApiVersion("v1")
@Tag(name = "Admin", description = "Admin operations endpoints")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final RoleBasedAccessControl rbac;

    @GetMapping("/actions")
    @Operation(summary = "Get admin actions", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Page<AdminAction>> getAdminActions(
            @PageableDefault(size = 20) Pageable pageable) {
        UUID adminUserId = rbac.getCurrentUserId();
        return ResponseEntity.ok(adminService.getAdminActions(adminUserId, pageable));
    }
}


