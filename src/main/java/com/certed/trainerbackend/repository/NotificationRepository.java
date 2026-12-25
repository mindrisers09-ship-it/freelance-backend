package com.certed.trainerbackend.repository;

import com.certed.trainerbackend.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.certed.trainerbackend.entity.NotificationType;

import java.util.List;



@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // All notifications of a user
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);

    // Unread notifications
    List<Notification> findByUserIdAndIsReadFalseOrderByCreatedAtDesc(Long userId);
List<Notification> findByRoleAndReferenceTypeOrderByCreatedAtDesc(
        String role,
        String referenceType
);

List<Notification> findByRoleAndReferenceTypeAndIsReadFalseOrderByCreatedAtDesc(
        String role,
        String referenceType
);

boolean existsByUserIdAndNotificationType(
        Long userId,
        NotificationType notificationType
);

long countByRoleAndReferenceTypeAndIsReadFalse(
        String role,
        String referenceType
);
    // Unread count
    long countByUserIdAndIsReadFalse(Long userId);

    // Notifications by role
    List<Notification> findByRoleOrderByCreatedAtDesc(String role);

    // Notifications by user and role
    List<Notification> findByUserIdAndRoleOrderByCreatedAtDesc(
            Long userId,
            String role
    );
}