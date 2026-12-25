
package com.certed.trainerbackend.controller;

import com.certed.trainerbackend.dto.SubscriptionUsageRequest;
import com.certed.trainerbackend.dto.SubscriptionUsageResponse;
import com.certed.trainerbackend.entity.SubscriptionPurchase;
import com.certed.trainerbackend.service.SubscriptionUsageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subscription-usage")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class SubscriptionUsageController {

    private final SubscriptionUsageService usageService;

    @PostMapping
    public ResponseEntity<SubscriptionUsageResponse> create(
            @RequestBody SubscriptionUsageRequest request
    ) {
        return ResponseEntity.ok(
                usageService.create(request)
        );
    }

    @GetMapping
    public ResponseEntity<List<SubscriptionUsageResponse>> getAll() {

        return ResponseEntity.ok(
                usageService.getAll()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubscriptionUsageResponse> getById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                usageService.getById(id)
        );
    }

    @GetMapping("/purchase/{purchaseId}")
    public ResponseEntity<List<SubscriptionUsageResponse>> getByPurchase(
            @PathVariable Long purchaseId
    ) {

        return ResponseEntity.ok(
                usageService.getByPurchase(purchaseId)
        );
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<SubscriptionUsageResponse>> getByUser(
            @PathVariable Long userId,
            @RequestParam SubscriptionPurchase.UserType userType
    ) {

        return ResponseEntity.ok(
                usageService.getByUser(
                        userId,
                        userType
                )
        );
    }

    @GetMapping("/active")
    public ResponseEntity<SubscriptionUsageResponse> getActive(
            @RequestParam Long userId,
            @RequestParam SubscriptionPurchase.UserType userType,
            @RequestParam String featureCode
    ) {

        return ResponseEntity.ok(
                usageService.getActiveFeatureUsage(
                        userId,
                        userType,
                        featureCode
                )
        );
    }

    @GetMapping("/check")
    public ResponseEntity<Boolean> check(
            @RequestParam Long userId,
            @RequestParam SubscriptionPurchase.UserType userType,
            @RequestParam String featureCode
    ) {

        return ResponseEntity.ok(
                usageService.canUseFeature(
                        userId,
                        userType,
                        featureCode
                )
        );
    }

    @PostMapping("/increment")
    public ResponseEntity<SubscriptionUsageResponse> increment(
            @RequestParam Long userId,
            @RequestParam SubscriptionPurchase.UserType userType,
            @RequestParam String featureCode
    ) {

        return ResponseEntity.ok(
                usageService.incrementUsage(
                        userId,
                        userType,
                        featureCode
                )
        );
    }

    @PostMapping("/decrement")
    public ResponseEntity<SubscriptionUsageResponse> decrement(
            @RequestParam Long userId,
            @RequestParam SubscriptionPurchase.UserType userType,
            @RequestParam String featureCode
    ) {

        return ResponseEntity.ok(
                usageService.decrementUsage(
                        userId,
                        userType,
                        featureCode
                )
        );
    }

    @PutMapping("/{id}/reset")
    public ResponseEntity<SubscriptionUsageResponse> reset(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                usageService.resetUsage(id)
        );
    }

    @PutMapping("/{id}/limit")
    public ResponseEntity<SubscriptionUsageResponse> updateLimit(
            @PathVariable Long id,
            @RequestParam Integer limit
    ) {

        return ResponseEntity.ok(
                usageService.updateLimit(
                        id,
                        limit
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id
    ) {

        usageService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
