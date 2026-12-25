
package com.certed.trainerbackend.repository;

import com.certed.trainerbackend.entity.SubscriptionPurchase;
import com.certed.trainerbackend.entity.SubscriptionUsage;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SubscriptionUsageRepository
        extends JpaRepository<SubscriptionUsage, Long> {

    Optional<SubscriptionUsage>
    findBySubscriptionPurchase_IdAndFeatureCode(
            Long subscriptionPurchaseId,
            String featureCode
    );

    List<SubscriptionUsage>
    findBySubscriptionPurchase_Id(Long subscriptionPurchaseId);

    List<SubscriptionUsage>
    findByUserIdAndUserType(
            Long userId,
            SubscriptionPurchase.UserType userType
    );

    Optional<SubscriptionUsage>
    findByUserIdAndUserTypeAndFeatureCode(
            Long userId,
            SubscriptionPurchase.UserType userType,
            String featureCode
    );

    // Get ALL active, paid and non-expired usage records
    @Query("""
        SELECT su
        FROM SubscriptionUsage su
        JOIN su.subscriptionPurchase sp
        WHERE su.userId = :userId
          AND su.userType = :userType
          AND su.featureCode = :featureCode
          AND sp.status =
              com.certed.trainerbackend.entity.SubscriptionPurchase.SubscriptionStatus.ACTIVE
          AND sp.paymentStatus =
              com.certed.trainerbackend.entity.SubscriptionPurchase.PaymentStatus.PAID
          AND sp.expiryDate > CURRENT_TIMESTAMP
        ORDER BY su.id ASC
    """)
    List<SubscriptionUsage> findActiveUsage(
            @Param("userId") Long userId,
            @Param("userType") SubscriptionPurchase.UserType userType,
            @Param("featureCode") String featureCode
    );

    // Lock ALL eligible usage rows while consuming quota
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT su
        FROM SubscriptionUsage su
        JOIN su.subscriptionPurchase sp
        WHERE su.userId = :userId
          AND su.userType = :userType
          AND su.featureCode = :featureCode
          AND sp.status =
              com.certed.trainerbackend.entity.SubscriptionPurchase.SubscriptionStatus.ACTIVE
          AND sp.paymentStatus =
              com.certed.trainerbackend.entity.SubscriptionPurchase.PaymentStatus.PAID
          AND sp.expiryDate > CURRENT_TIMESTAMP
        ORDER BY su.id ASC
    """)
    List<SubscriptionUsage> findActiveUsageForUpdate(
            @Param("userId") Long userId,
            @Param("userType") SubscriptionPurchase.UserType userType,
            @Param("featureCode") String featureCode
    );

    @Query("""
        SELECT su
        FROM SubscriptionUsage su
        WHERE su.subscriptionPurchase.id = :purchaseId
        ORDER BY su.featureCode
    """)
    List<SubscriptionUsage> findUsageByPurchaseId(
            @Param("purchaseId") Long purchaseId
    );

    boolean existsBySubscriptionPurchase_IdAndFeatureCode(
            Long subscriptionPurchaseId,
            String featureCode
    );
}
