
package com.certed.trainerbackend.repository;

import com.certed.trainerbackend.entity.SubscriptionPurchase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionPurchaseRepository
        extends JpaRepository<SubscriptionPurchase, Long> {

    List<SubscriptionPurchase>
    findByUserIdOrderByCreatedAtDesc(Long userId);

    List<SubscriptionPurchase>
    findByUserIdAndStatus(
            Long userId,
            SubscriptionPurchase.SubscriptionStatus status
    );

    Optional<SubscriptionPurchase>
    findFirstByUserIdAndUserTypeAndStatusOrderByCreatedAtDesc(
            Long userId,
            SubscriptionPurchase.UserType userType,
            SubscriptionPurchase.SubscriptionStatus status
    );

    // Get all active, paid and unexpired purchases
    List<SubscriptionPurchase>
    findByUserIdAndUserTypeAndStatusAndPaymentStatusAndExpiryDateAfterOrderByCreatedAtAsc(
            Long userId,
            SubscriptionPurchase.UserType userType,
            SubscriptionPurchase.SubscriptionStatus status,
            SubscriptionPurchase.PaymentStatus paymentStatus,
            LocalDateTime currentDateTime
    );

    Optional<SubscriptionPurchase>
    findByTransactionId(String transactionId);

    boolean existsByTransactionId(String transactionId);
}
