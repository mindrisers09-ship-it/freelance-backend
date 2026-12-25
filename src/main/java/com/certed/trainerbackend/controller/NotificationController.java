package com.certed.trainerbackend.controller;

import com.certed.trainerbackend.dto.NotificationRequestDTO;
import com.certed.trainerbackend.dto.NotificationResponseDTO;
import com.certed.trainerbackend.service.NotificationService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    private final NotificationService notificationService;


    public NotificationController(
            NotificationService notificationService
    ) {
        this.notificationService = notificationService;
    }

    // =========================================================
// GET ADMIN PARTNER NOTIFICATIONS
// GET /api/notifications/admin/partners
// =========================================================

@GetMapping("/admin/partners")
public ResponseEntity<List<NotificationResponseDTO>>
getAdminPartnerNotifications(
        @RequestParam(defaultValue = "false") boolean unreadOnly) {

    return ResponseEntity.ok(
            notificationService.getAdminPartnerNotifications(unreadOnly)
    );
}

// =========================================================
// GET ADMIN PARTNER UNREAD COUNT
// GET /api/notifications/admin/partners/unread-count
// =========================================================

@GetMapping("/admin/partners/unread-count")
public ResponseEntity<Map<String, Long>>
getAdminPartnerUnreadCount() {

    Map<String, Long> response = new HashMap<>();

    response.put(
            "unreadCount",
            notificationService.getAdminPartnerUnreadCount()
    );

    return ResponseEntity.ok(response);
}


    // =========================================================
    // CREATE NOTIFICATION
    // POST /api/notifications
    // =========================================================

    @PostMapping
    public ResponseEntity<NotificationResponseDTO> createNotification(
            @RequestBody NotificationRequestDTO request
    ) {

        NotificationResponseDTO response =
                notificationService.createNotification(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    // =========================================================
    // GET USER NOTIFICATIONS
    // GET /api/notifications/user/{userId}
    // =========================================================

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<NotificationResponseDTO>>
    getUserNotifications(
            @PathVariable Long userId
    ) {

        return ResponseEntity.ok(
                notificationService.getUserNotifications(userId)
        );
    }


    // =========================================================
    // GET NOTIFICATION BY ID
    // GET /api/notifications/{id}
    // =========================================================

    @GetMapping("/{id}")
    public ResponseEntity<NotificationResponseDTO>
    getNotificationById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                notificationService.getNotificationById(id)
        );
    }


    // =========================================================
    // GET UNREAD NOTIFICATIONS
    // GET /api/notifications/user/{userId}/unread
    // =========================================================

    @GetMapping("/user/{userId}/unread")
    public ResponseEntity<List<NotificationResponseDTO>>
    getUnreadNotifications(
            @PathVariable Long userId
    ) {

        return ResponseEntity.ok(
                notificationService.getUnreadNotifications(userId)
        );
    }


    // =========================================================
    // GET UNREAD COUNT
    // GET /api/notifications/user/{userId}/unread-count
    // =========================================================

    @GetMapping("/user/{userId}/unread-count")
    public ResponseEntity<Map<String, Long>>
    getUnreadCount(
            @PathVariable Long userId
    ) {

        long count =
                notificationService.getUnreadCount(userId);

        Map<String, Long> response = new HashMap<>();

        response.put("unreadCount", count);

        return ResponseEntity.ok(response);
    }


    // =========================================================
    // MARK AS READ
    // PUT /api/notifications/{id}/read
    // =========================================================

    @PutMapping("/{id}/read")
    public ResponseEntity<NotificationResponseDTO>
    markAsRead(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                notificationService.markAsRead(id)
        );
    }


    // =========================================================
    // MARK ALL AS READ
    // PUT /api/notifications/user/{userId}/read-all
    // =========================================================

    @PutMapping("/user/{userId}/read-all")
    public ResponseEntity<Map<String, String>>
    markAllAsRead(
            @PathVariable Long userId
    ) {

        notificationService.markAllAsRead(userId);

        Map<String, String> response = new HashMap<>();

        response.put(
                "message",
                "All notifications marked as read"
        );

        return ResponseEntity.ok(response);
    }


    // =========================================================
    // GET BY ROLE
    // GET /api/notifications/role/{role}
    // =========================================================

    @GetMapping("/role/{role}")
    public ResponseEntity<List<NotificationResponseDTO>>
    getNotificationsByRole(
            @PathVariable String role
    ) {

        return ResponseEntity.ok(
                notificationService.getNotificationsByRole(role)
        );
    }


    // =========================================================
    // GET BY USER + ROLE
    // GET /api/notifications/user/{userId}/role/{role}
    // =========================================================

    @GetMapping("/user/{userId}/role/{role}")
    public ResponseEntity<List<NotificationResponseDTO>>
    getByUserAndRole(
            @PathVariable Long userId,
            @PathVariable String role
    ) {

        return ResponseEntity.ok(
                notificationService.getByUserAndRole(
                        userId,
                        role
                )
        );
    }


    // =========================================================
    // DELETE
    // DELETE /api/notifications/{id}
    // =========================================================

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>>
    deleteNotification(
            @PathVariable Long id
    ) {

        notificationService.deleteNotification(id);

        Map<String, String> response = new HashMap<>();

        response.put(
                "message",
                "Notification deleted successfully"
        );

        return ResponseEntity.ok(response);
    }
}