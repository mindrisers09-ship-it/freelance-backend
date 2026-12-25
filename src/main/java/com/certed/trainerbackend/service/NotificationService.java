package com.certed.trainerbackend.service;

import com.certed.trainerbackend.dto.NotificationRequestDTO;
import com.certed.trainerbackend.dto.NotificationResponseDTO;
import com.certed.trainerbackend.entity.Notification;
import com.certed.trainerbackend.repository.NotificationRepository;
import com.certed.trainerbackend.entity.NotificationType;
import com.certed.trainerbackend.repository.InterviewRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
private final InterviewRepository interviewRepository;

    // =====================================================
// CREATE PARTNER FIRST-LOGIN WELCOME NOTIFICATION
// =====================================================

public void createPartnerWelcomeNotification(Long userId) {

    if (userId == null) {
        throw new IllegalArgumentException(
                "Partner user ID cannot be null."
        );
    }

    // Prevent duplicate welcome notifications
    boolean alreadyExists =
            notificationRepository.existsByUserIdAndNotificationType(
                    userId,
                    NotificationType.PARTNER_WELCOME
            );

    if (alreadyExists) {
        System.out.println(
                "Partner welcome notification already exists for user: "
                        + userId
        );
        return;
    }

    Notification notification = new Notification();

    notification.setUserId(userId);
    notification.setRole("PARTNER");

    notification.setTitle("Welcome to CertED!");

    notification.setMessage(
            "Welcome to CertED! Your partner account is now active. "
            + "Explore your dashboard to manage your profile, "
            + "discover talent, and get started."
    );

    notification.setNotificationType(
            NotificationType.PARTNER_WELCOME
    );

    notification.setReferenceId(userId);
    notification.setReferenceType("PARTNER");

    notification.setIsRead(false);

    notificationRepository.save(notification);

    System.out.println(
            "Partner welcome notification created for user: " + userId
    );
}


    public NotificationService(
        NotificationRepository notificationRepository,
        InterviewRepository interviewRepository
) {
    this.notificationRepository = notificationRepository;
    this.interviewRepository = interviewRepository;
}

    // =========================================================
// GET ADMIN PARTNER NOTIFICATIONS
// =========================================================

public List<NotificationResponseDTO> getAdminPartnerNotifications(
        boolean unreadOnly) {

    List<Notification> notifications;

    if (unreadOnly) {
        notifications = notificationRepository
                .findByRoleAndReferenceTypeAndIsReadFalseOrderByCreatedAtDesc(
                        "ADMIN",
                        "PARTNER"
                );
    } else {
        notifications = notificationRepository
                .findByRoleAndReferenceTypeOrderByCreatedAtDesc(
                        "ADMIN",
                        "PARTNER"
                );
    }

    return notifications.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
}

// =========================================================
// GET ADMIN PARTNER UNREAD COUNT
// =========================================================

public long getAdminPartnerUnreadCount() {
    return notificationRepository
            .countByRoleAndReferenceTypeAndIsReadFalse(
                    "ADMIN",
                    "PARTNER"
            );
}


    // =========================================================
    // CREATE NOTIFICATION
    // =========================================================

    public NotificationResponseDTO createNotification(
            NotificationRequestDTO request
    ) {

        Notification notification = new Notification();

        notification.setUserId(request.getUserId());
        notification.setRole(request.getRole());
        notification.setTitle(request.getTitle());
        notification.setMessage(request.getMessage());
        notification.setNotificationType(request.getNotificationType());
        notification.setReferenceId(request.getReferenceId());
        notification.setReferenceType(request.getReferenceType());

        notification.setIsRead(false);

        Notification saved = notificationRepository.save(notification);

        return convertToDTO(saved);
    }


    // =========================================================
    // GET ALL NOTIFICATIONS OF USER
    // =========================================================

    public List<NotificationResponseDTO> getUserNotifications(
            Long userId
    ) {

        return notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }


    // =========================================================
    // GET NOTIFICATION BY ID
    // =========================================================

    public NotificationResponseDTO getNotificationById(Long id) {

        Notification notification = notificationRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Notification not found with id: " + id
                        )
                );

        return convertToDTO(notification);
    }


    // =========================================================
    // GET UNREAD NOTIFICATIONS
    // =========================================================

    public List<NotificationResponseDTO> getUnreadNotifications(
            Long userId
    ) {

        return notificationRepository
                .findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }


    // =========================================================
    // GET UNREAD COUNT
    // =========================================================

    public long getUnreadCount(Long userId) {

        return notificationRepository
                .countByUserIdAndIsReadFalse(userId);
    }


    // =========================================================
    // MARK ONE NOTIFICATION AS READ
    // =========================================================

    public NotificationResponseDTO markAsRead(Long id) {

        Notification notification = notificationRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Notification not found with id: " + id
                        )
                );

        notification.setIsRead(true);

        Notification updated = notificationRepository.save(notification);

        return convertToDTO(updated);
    }


    // =========================================================
    // MARK ALL NOTIFICATIONS AS READ
    // =========================================================

    public void markAllAsRead(Long userId) {

        List<Notification> notifications =
                notificationRepository
                        .findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);

        for (Notification notification : notifications) {
            notification.setIsRead(true);
        }

        notificationRepository.saveAll(notifications);
    }


    // =========================================================
    // DELETE NOTIFICATION
    // =========================================================

    public void deleteNotification(Long id) {

        if (!notificationRepository.existsById(id)) {
            throw new RuntimeException(
                    "Notification not found with id: " + id
            );
        }

        notificationRepository.deleteById(id);
    }


    // =========================================================
    // GET NOTIFICATIONS BY ROLE
    // =========================================================

    public List<NotificationResponseDTO> getNotificationsByRole(
            String role
    ) {

        return notificationRepository
                .findByRoleOrderByCreatedAtDesc(role)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }


    // =========================================================
    // GET NOTIFICATIONS BY USER + ROLE
    // =========================================================

    public List<NotificationResponseDTO> getByUserAndRole(
            Long userId,
            String role
    ) {

        return notificationRepository
                .findByUserIdAndRoleOrderByCreatedAtDesc(userId, role)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }


    // =========================================================
    // ENTITY → DTO
    // =========================================================
private NotificationResponseDTO convertToDTO(
        Notification notification
) {
    NotificationResponseDTO dto =
            new NotificationResponseDTO();

    dto.setId(notification.getId());
    dto.setUserId(notification.getUserId());
    dto.setRole(notification.getRole());
    dto.setTitle(notification.getTitle());
    dto.setMessage(notification.getMessage());

    dto.setNotificationType(
            notification.getNotificationType()
    );

    dto.setReferenceId(
            notification.getReferenceId()
    );

    dto.setReferenceType(
            notification.getReferenceType()
    );

    dto.setIsRead(notification.getIsRead());
    dto.setCreatedAt(notification.getCreatedAt());

    // Fetch saved interview response
    if (
            notification.getNotificationType()
                    == NotificationType.INTERVIEW_CREATED
            && "JOB_APPLICATION".equalsIgnoreCase(
                    notification.getReferenceType()
            )
            && notification.getReferenceId() != null
    ) {
        interviewRepository
                .findByApplicationId(
                        notification.getReferenceId()
                )
                .ifPresent(interview -> {
                    if (interview.getInterviewStatus() != null) {
                        dto.setInterviewResponse(
                                interview.getInterviewStatus().name()
                        );
                    }
                });
    }

    return dto;
}
}