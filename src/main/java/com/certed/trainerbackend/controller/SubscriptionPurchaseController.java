package com.certed.trainerbackend.controller;

import com.certed.trainerbackend.dto.PaymentSuccessRequest;
import com.certed.trainerbackend.dto.SubscriptionPurchaseRequest;
import com.certed.trainerbackend.entity.SubscriptionPurchase;
import com.certed.trainerbackend.service.SubscriptionPurchaseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.certed.trainerbackend.entity.Partner;
import com.certed.trainerbackend.entity.User;
import com.certed.trainerbackend.service.PartnerService;
import com.certed.trainerbackend.repository.UserRepository;

import java.util.Map;
import java.util.Optional;
import java.util.List;

@RestController
@RequestMapping("/api/subscription-purchases")
@CrossOrigin(origins = "*")
public class SubscriptionPurchaseController {

    private final SubscriptionPurchaseService service;
private final PartnerService partnerService;
private final UserRepository userRepository;

public SubscriptionPurchaseController(
        SubscriptionPurchaseService service,
        PartnerService partnerService,
        UserRepository userRepository
) {
    this.service = service;
    this.partnerService = partnerService;
    this.userRepository = userRepository;
}

    /**
     * Create PENDING purchase.
     *
     * User clicks Choose Plan.
     */
    @PostMapping
    public ResponseEntity<SubscriptionPurchase>
    createPurchase(
            @RequestBody SubscriptionPurchaseRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        service.createPurchase(
                                request
                        )
                );
    }

    /**
     * Payment success.
     *
     * PENDING -> ACTIVE
     */
    @PostMapping("/payment-success")
    public ResponseEntity<SubscriptionPurchase>
    paymentSuccess(
            @RequestBody PaymentSuccessRequest request
    ) {

        return ResponseEntity.ok(
                service.paymentSuccess(
                        request
                )
        );
    }

    /**
     * Payment failed.
     */
    @PostMapping("/{id}/payment-failed")
    public ResponseEntity<SubscriptionPurchase>
    paymentFailed(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                service.paymentFailed(id)
        );
    }

    /**
     * Get purchase by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<SubscriptionPurchase>
    getById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                service.getById(id)
        );
    }

    /**
     * User purchase history.
     */
    /**
 * Get all subscription purchases for a partner.
 * GET /api/subscription-purchases/partner/{partnerId}
 */
@GetMapping("/partner/{partnerId}")
public ResponseEntity<?> getPartnerPurchases(
        @PathVariable Long partnerId
) {
    // Find the partner record.
    Optional<Partner> partnerOptional =
            partnerService.getPartnerById(partnerId);

    if (partnerOptional.isEmpty()) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "message",
                        "Partner not found: " + partnerId
                ));
    }

    Partner partner = partnerOptional.get();

    if (partner.getEmail() == null ||
            partner.getEmail().isBlank()) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "message",
                        "Partner email is missing"
                ));
    }

    // Match the partner to the login account using email.
    String email = partner.getEmail()
            .trim()
            .toLowerCase();

    Optional<User> userOptional =
            userRepository.findByEmail(email);

    if (userOptional.isEmpty()) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "message",
                        "No login account found for partner: " + email
                ));
    }

    User user = userOptional.get();

    // Return the existing purchases belonging to that user.
    return ResponseEntity.ok(
            service.getUserPurchases(user.getId())
    );
}
    @GetMapping("/user/{userId}")
public ResponseEntity<?> getUserPurchases(
        @PathVariable Long userId,
        org.springframework.security.core.Authentication authentication
) {
    if (authentication == null || !authentication.isAuthenticated()) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Please login"));
    }

    String email = authentication.getName();

    Optional<User> userOptional = userRepository.findByEmail(
            email.trim().toLowerCase()
    );

    if (userOptional.isEmpty()) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", "User account not found"));
    }

    User loggedInUser = userOptional.get();

    boolean isAdmin = authentication.getAuthorities().stream()
            .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_ADMIN"));

    if (!isAdmin && !loggedInUser.getId().equals(userId)) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("message", "You cannot access another user's purchases"));
    }

    return ResponseEntity.ok(service.getUserPurchases(userId));
}
    /**
     * Active subscription.
     */
    /**
 * Get active subscription by user ID and user type.
 *
 * Example:
 * GET /api/subscription-purchases/user/5/active?userType=PARTNER
 */
@GetMapping("/user/{userId}/active")
public ResponseEntity<SubscriptionPurchase> getActiveSubscription(
        @PathVariable Long userId,
        @RequestParam SubscriptionPurchase.UserType userType
) {
    SubscriptionPurchase purchase =
            service.getActiveSubscription(userId, userType);

    if (purchase == null) {
        return ResponseEntity.noContent().build();
    }

    return ResponseEntity.ok(purchase);
}
    /**
     * Cancel subscription.
     */
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<SubscriptionPurchase>
    cancel(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                service.cancelPurchase(id)
        );
    }
}