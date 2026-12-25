
package com.certed.trainerbackend.service.impl;

import com.certed.trainerbackend.dto.PaymentSuccessRequest;
import com.certed.trainerbackend.dto.SubscriptionPurchaseRequest;
import com.certed.trainerbackend.entity.SubscriptionProduct;
import com.certed.trainerbackend.entity.SubscriptionPurchase;
import com.certed.trainerbackend.repository.SubscriptionProductRepository;
import com.certed.trainerbackend.repository.SubscriptionPurchaseRepository;
import com.certed.trainerbackend.service.SubscriptionPurchaseService;
import com.certed.trainerbackend.service.SubscriptionUsageService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class SubscriptionPurchaseServiceImpl
        implements SubscriptionPurchaseService {

    private final SubscriptionPurchaseRepository purchaseRepository;
    private final SubscriptionProductRepository productRepository;
    private final SubscriptionUsageService usageService;

    private static final BigDecimal GST_RATE =
            new BigDecimal("0.18");

    public SubscriptionPurchaseServiceImpl(
            SubscriptionPurchaseRepository purchaseRepository,
            SubscriptionProductRepository productRepository,
            SubscriptionUsageService usageService
    ) {
        this.purchaseRepository = purchaseRepository;
        this.productRepository = productRepository;
        this.usageService = usageService;
    }

    // =====================================================
    // CREATE PURCHASE
    // =====================================================

    
@Override
public SubscriptionPurchase createPurchase(
        SubscriptionPurchaseRequest request
) {

    if (request == null) {
        throw new RuntimeException("Purchase request cannot be null");
    }

    if (request.getSubscriptionProductId() == null) {
        throw new RuntimeException("Subscription product ID is required");
    }

    if (request.getUserId() == null) {
        throw new RuntimeException("User ID is required");
    }

    if (request.getUserType() == null) {
        throw new RuntimeException("User type is required");
    }

    // GET PLAN
    SubscriptionProduct product =
            productRepository.findById(request.getSubscriptionProductId())
                    .orElseThrow(() ->
                            new RuntimeException("Subscription plan not found")
                    );

    if (!Boolean.TRUE.equals(product.getIsActive())) {
        throw new RuntimeException("Subscription plan is inactive");
    }

    // CHECK USER TYPE
    if (product.getUserType() != null &&
            !product.getUserType().name()
                    .equals(request.getUserType().name())) {

        throw new RuntimeException(
                "This plan is not available for " + request.getUserType()
        );
    }

    // PRICE
    BigDecimal price = product.getPrice() != null
            ? product.getPrice()
            : BigDecimal.ZERO;

    // DISCOUNT
    BigDecimal discount = request.getDiscountAmount() != null
            ? request.getDiscountAmount()
            : BigDecimal.ZERO;

    if (discount.compareTo(BigDecimal.ZERO) < 0) {
        discount = BigDecimal.ZERO;
    }

    if (discount.compareTo(price) > 0) {
        discount = price;
    }

    // TAXABLE AMOUNT
    BigDecimal taxableAmount = price.subtract(discount);

    // GST
    BigDecimal gst = taxableAmount
            .multiply(GST_RATE)
            .setScale(2, RoundingMode.HALF_UP);

    // TOTAL
    BigDecimal total = taxableAmount
            .add(gst)
            .setScale(2, RoundingMode.HALF_UP);

    // CREATE PURCHASE
    SubscriptionPurchase purchase = new SubscriptionPurchase();

    purchase.setSubscriptionProductId(product.getId());

    purchase.setUserId(request.getUserId());
    purchase.setUserType(request.getUserType());

    purchase.setPlanName(product.getName());
    purchase.setPlanCode(product.getCode());

    purchase.setPrice(price);
    purchase.setDiscountAmount(discount);
    purchase.setGstAmount(gst);
    purchase.setTotalAmount(total);

    purchase.setPaymentMethod(request.getPaymentMethod());

    purchase.setPaymentStatus(
            SubscriptionPurchase.PaymentStatus.PENDING
    );

    purchase.setStatus(
            SubscriptionPurchase.SubscriptionStatus.PENDING
    );

    // COPY PLAN LIMITS
    purchase.setResumeLimit(safeInt(product.getResumeLimit()));
    purchase.setResumeUsed(0);

    purchase.setJobPostLimit(safeInt(product.getJobPostLimit()));
    purchase.setJobPostUsed(0);

    purchase.setJobInviteLimit(safeInt(product.getJobInviteLimit()));
    purchase.setJobInviteUsed(0);

    purchase.setProfileViewLimit(safeInt(product.getProfileViewLimit()));
    purchase.setProfileViewUsed(0);

    return purchaseRepository.save(purchase);
}

    // =====================================================
    // PAYMENT SUCCESS
    // =====================================================

    @Override
    public SubscriptionPurchase paymentSuccess(
            PaymentSuccessRequest request
    ) {

        if (request == null ||
                request.getPurchaseId() == null) {

            throw new RuntimeException(
                    "Purchase ID is required"
            );
        }

        SubscriptionPurchase purchase =
                getById(request.getPurchaseId());

        // ALREADY PAID

        if (purchase.getPaymentStatus() ==
                SubscriptionPurchase.PaymentStatus.PAID) {

            return purchase;
        }

        // CANCELLED

        if (purchase.getStatus() ==
                SubscriptionPurchase.SubscriptionStatus.CANCELLED) {

            throw new RuntimeException(
                    "Cancelled purchase cannot be activated"
            );
        }

        // TRANSACTION ID

        if (request.getTransactionId() == null ||
                request.getTransactionId().trim().isEmpty()) {

            throw new RuntimeException(
                    "Transaction ID is required"
            );
        }

        String transactionId =
                request.getTransactionId().trim();

        // DUPLICATE TRANSACTION

        if (purchaseRepository.existsByTransactionId(transactionId)) {

            SubscriptionPurchase existing =
                    purchaseRepository
                            .findByTransactionId(transactionId)
                            .orElse(null);

            if (existing != null &&
                    !existing.getId().equals(purchase.getId())) {

                throw new RuntimeException(
                        "Transaction ID already used"
                );
            }
        }

        // -------------------------------------------------
        // CHECK OTHER ACTIVE PLAN
        // USER ID + USER TYPE + STATUS
        // -------------------------------------------------

 

        // =================================================
        // GET PRODUCT
        // =================================================

        SubscriptionProduct product =
                productRepository.findById(
                        purchase.getSubscriptionProductId()
                ).orElseThrow(() ->
                        new RuntimeException(
                                "Subscription product not found"
                        )
                );

        // =================================================
        // START + EXPIRY
        // =================================================

        LocalDateTime start =
                LocalDateTime.now();

        int validityDays =
                product.getValidityDays() != null
                        ? product.getValidityDays()
                        : 30;

        if (validityDays <= 0) {
            validityDays = 30;
        }

        LocalDateTime expiry =
                start.plusDays(validityDays);

        // =================================================
        // UPDATE PURCHASE
        // =================================================

        purchase.setPurchaseDate(start);
        purchase.setStartDate(start);
        purchase.setExpiryDate(expiry);
        purchase.setTransactionId(transactionId);

        if (request.getPaymentMethod() != null &&
                !request.getPaymentMethod().trim().isEmpty()) {

            purchase.setPaymentMethod(
                    request.getPaymentMethod().trim()
            );
        }

        purchase.setPaymentStatus(
                SubscriptionPurchase.PaymentStatus.PAID
        );

        purchase.setStatus(
                SubscriptionPurchase.SubscriptionStatus.ACTIVE
        );

        // =================================================
        // SAVE ACTIVE PURCHASE
        // =================================================

        SubscriptionPurchase savedPurchase =
                purchaseRepository.save(purchase);

        purchaseRepository.flush();

        // =================================================
        // INITIALIZE USAGE
        // =================================================

        usageService.initializeUsage(
                savedPurchase,
                safeInt(savedPurchase.getJobPostLimit()),
                safeInt(savedPurchase.getJobInviteLimit()),
                safeInt(savedPurchase.getResumeLimit()),
                safeInt(savedPurchase.getProfileViewLimit())
        );

        return savedPurchase;
    }

    // =====================================================
    // PAYMENT FAILED
    // =====================================================

    @Override
    public SubscriptionPurchase paymentFailed(Long purchaseId) {

        if (purchaseId == null) {
            throw new RuntimeException(
                    "Purchase ID is required"
            );
        }

        SubscriptionPurchase purchase =
                getById(purchaseId);

        purchase.setPaymentStatus(
                SubscriptionPurchase.PaymentStatus.FAILED
        );

        purchase.setStatus(
                SubscriptionPurchase.SubscriptionStatus.FAILED
        );

        return purchaseRepository.save(purchase);
    }

    // =====================================================
    // GET BY ID
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public SubscriptionPurchase getById(Long id) {

        if (id == null) {
            throw new RuntimeException(
                    "Purchase ID is required"
            );
        }

        return purchaseRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Purchase not found: " + id
                        )
                );
    }

    // =====================================================
    // GET USER PURCHASES
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionPurchase> getUserPurchases(Long userId) {

        if (userId == null) {
            throw new RuntimeException(
                    "User ID is required"
            );
        }

        return purchaseRepository
                .findByUserIdOrderByCreatedAtDesc(userId);
    }

    // =====================================================
    // GET ACTIVE SUBSCRIPTION
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public SubscriptionPurchase getActiveSubscription(
            Long userId,
            SubscriptionPurchase.UserType userType
    ) {

        if (userId == null) {
            throw new RuntimeException(
                    "User ID is required"
            );
        }

        if (userType == null) {
            throw new RuntimeException(
                    "User type is required"
            );
        }

        SubscriptionPurchase purchase =
                purchaseRepository
                        .findFirstByUserIdAndUserTypeAndStatusOrderByCreatedAtDesc(
                                userId,
                                userType,
                                SubscriptionPurchase.SubscriptionStatus.ACTIVE
                        )
                        .orElse(null);

        if (purchase == null) {
            return null;
        }

        // CHECK EXPIRY

        if (purchase.getExpiryDate() != null &&
                !purchase.getExpiryDate()
                        .isAfter(LocalDateTime.now())) {

            return null;
        }

        return purchase;
    }

    // =====================================================
    // CANCEL PURCHASE
    // =====================================================

    @Override
    public SubscriptionPurchase cancelPurchase(Long id) {

        SubscriptionPurchase purchase =
                getById(id);

        if (purchase.getStatus() ==
                SubscriptionPurchase.SubscriptionStatus.EXPIRED) {

            throw new RuntimeException(
                    "Expired subscription cannot be cancelled"
            );
        }

        if (purchase.getStatus() ==
                SubscriptionPurchase.SubscriptionStatus.CANCELLED) {

            return purchase;
        }

        purchase.setStatus(
                SubscriptionPurchase.SubscriptionStatus.CANCELLED
        );

        return purchaseRepository.save(purchase);
    }

    // =====================================================
    // EXPIRE SUBSCRIPTIONS
    // =====================================================

    @Override
    public void expireSubscriptions() {

        List<SubscriptionPurchase> purchases =
                purchaseRepository.findAll();

        LocalDateTime now =
                LocalDateTime.now();

        for (SubscriptionPurchase purchase : purchases) {

            if (purchase.getStatus() ==
                    SubscriptionPurchase.SubscriptionStatus.ACTIVE) {

                if (purchase.getExpiryDate() != null &&
                        !purchase.getExpiryDate().isAfter(now)) {

                    purchase.setStatus(
                            SubscriptionPurchase.SubscriptionStatus.EXPIRED
                    );

                    purchaseRepository.save(purchase);
                }
            }
        }
    }

    // =====================================================
    // SAFE INTEGER
    // =====================================================

    private int safeInt(Integer value) {

        return value != null ? value : 0;
    }
}
