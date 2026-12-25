package com.certed.trainerbackend.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SubscriptionExpiryScheduler {

    private final SubscriptionPurchaseService purchaseService;

    public SubscriptionExpiryScheduler(
            SubscriptionPurchaseService purchaseService
    ) {
        this.purchaseService = purchaseService;
    }

    /**
     * Runs every hour.
     */
    @Scheduled(
            fixedRate = 3600000
    )
    public void expireSubscriptions() {

        purchaseService.expireSubscriptions();
    }
}