package com.workoutapp.api.v1.notifications;

import com.workoutapp.common.api.ApiVersion;
import com.workoutapp.common.security.RoleBasedAccessControl;
import com.workoutapp.domain.notification.entity.Notification;
import com.workoutapp.domain.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/notifications")
@ApiVersion("v1")
@Tag(name = "Notifications", description = "Notification management endpoints")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final RoleBasedAccessControl rbac;

    @GetMapping("/my")
    @Operation(summary = "Get my notifications", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Page<Notification>> getMyNotifications(
            @PageableDefault(size = 20) Pageable pageable) {
        UUID userId = rbac.getCurrentUserId();
        return ResponseEntity.ok(notificationService.getUserNotifications(userId, pageable));
    }

    @GetMapping("/unread")
    @Operation(summary = "Get unread notifications", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Page<Notification>> getUnreadNotifications(
            @PageableDefault(size = 20) Pageable pageable) {
        UUID userId = rbac.getCurrentUserId();
        return ResponseEntity.ok(notificationService.getUnreadNotifications(userId, pageable));
    }

    @PostMapping("/{id}/read")
    @Operation(summary = "Mark notification as read", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Notification> markAsRead(@PathVariable UUID id) {
        return ResponseEntity.ok(notificationService.markAsRead(id));
    }

    @PostMapping("/read-all")
    @Operation(summary = "Mark all notifications as read", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> markAllAsRead() {
        UUID userId = rbac.getCurrentUserId();
        notificationService.markAllAsRead(userId);
        return ResponseEntity.ok().build();
    }
}


