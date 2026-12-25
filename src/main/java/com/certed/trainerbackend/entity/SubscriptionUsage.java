
package com.certed.trainerbackend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "subscription_usage",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_subscription_usage_feature",
            columnNames = {
                "subscription_purchase_id",
                "feature_code"
            }
        )
    },
    indexes = {
        @Index(
            name = "idx_subscription_usage_user",
            columnList = "user_id,user_type"
        ),
        @Index(
            name = "idx_subscription_usage_feature",
            columnList = "feature_code"
        )
    }
)
public class SubscriptionUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "subscription_purchase_id",
        nullable = false
    )
    private SubscriptionPurchase subscriptionPurchase;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_type", nullable = false, length = 20)
    private SubscriptionPurchase.UserType userType;

    @Column(name = "feature_code", nullable = false, length = 100)
    private String featureCode;

    @Column(name = "used_count", nullable = false)
    private Integer usedCount = 0;

    @Column(name = "allowed_limit", nullable = false)
    private Integer allowedLimit = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public SubscriptionUsage() {
    }

    public SubscriptionUsage(
            Long id,
            SubscriptionPurchase subscriptionPurchase,
            Long userId,
            SubscriptionPurchase.UserType userType,
            String featureCode,
            Integer usedCount,
            Integer allowedLimit,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        this.id = id;
        this.subscriptionPurchase = subscriptionPurchase;
        this.userId = userId;
        this.userType = userType;
        this.featureCode = featureCode;
        this.usedCount = usedCount;
        this.allowedLimit = allowedLimit;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        if (createdAt == null) {
            createdAt = now;
        }

        updatedAt = now;

        if (usedCount == null) {
            usedCount = 0;
        }

        if (allowedLimit == null) {
            allowedLimit = 0;
        }

        normalizeFeatureCode();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();

        if (usedCount == null) {
            usedCount = 0;
        }

        if (allowedLimit == null) {
            allowedLimit = 0;
        }

        normalizeFeatureCode();
    }

    private void normalizeFeatureCode() {
        if (featureCode != null) {
            featureCode = featureCode.trim().toUpperCase();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public SubscriptionPurchase getSubscriptionPurchase() {
        return subscriptionPurchase;
    }

    public void setSubscriptionPurchase(
            SubscriptionPurchase subscriptionPurchase) {
        this.subscriptionPurchase = subscriptionPurchase;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public SubscriptionPurchase.UserType getUserType() {
        return userType;
    }

    public void setUserType(SubscriptionPurchase.UserType userType) {
        this.userType = userType;
    }

    public String getFeatureCode() {
        return featureCode;
    }

    public void setFeatureCode(String featureCode) {
        this.featureCode = featureCode;
    }

    public Integer getUsedCount() {
        return usedCount;
    }

    public void setUsedCount(Integer usedCount) {
        this.usedCount = usedCount;
    }

    public Integer getAllowedLimit() {
        return allowedLimit;
    }

    public void setAllowedLimit(Integer allowedLimit) {
        this.allowedLimit = allowedLimit;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
