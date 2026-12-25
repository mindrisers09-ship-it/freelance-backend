
package com.certed.trainerbackend.dto;

import com.certed.trainerbackend.entity.SubscriptionPurchase;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionUsageResponse {

    private Long id;

    private Long subscriptionPurchaseId;

    private Long userId;

    private SubscriptionPurchase.UserType userType;

    private String featureCode;

    private Integer usedCount;

    private Integer allowedLimit;

    private Integer remainingCount;

    private Boolean limitReached;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}