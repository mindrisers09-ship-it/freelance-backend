
package com.certed.trainerbackend.dto;

import com.certed.trainerbackend.entity.SubscriptionPurchase;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionUsageRequest {

    private Long subscriptionPurchaseId;

    private Long userId;

    private SubscriptionPurchase.UserType userType;

    private String featureCode;

    private Integer usedCount;

    private Integer allowedLimit;
}
