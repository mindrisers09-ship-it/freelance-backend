package com.certed.trainerbackend.service;

import com.certed.trainerbackend.dto.PaymentSuccessRequest;
import com.certed.trainerbackend.dto.SubscriptionPurchaseRequest;
import com.certed.trainerbackend.entity.SubscriptionPurchase;

import java.util.List;

public interface SubscriptionPurchaseService {

    SubscriptionPurchase createPurchase(
            SubscriptionPurchaseRequest request
    );

    SubscriptionPurchase paymentSuccess(
            PaymentSuccessRequest request
    );

    SubscriptionPurchase paymentFailed(
            Long purchaseId
    );

    SubscriptionPurchase getById(
            Long id
    );

    List<SubscriptionPurchase> getUserPurchases(
            Long userId
    );

    SubscriptionPurchase getActiveSubscription(
        Long userId,
        SubscriptionPurchase.UserType userType
);

    SubscriptionPurchase cancelPurchase(
            Long id
    );

    void expireSubscriptions();
}