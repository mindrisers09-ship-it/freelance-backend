package com.certed.trainerbackend.dto;

import com.certed.trainerbackend.entity.SubscriptionPurchase;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionPurchaseRequest {

    private Long subscriptionProductId;

    private Long userId;

    private SubscriptionPurchase.UserType userType;

    private String paymentMethod;

    private BigDecimal discountAmount;
}