package com.certed.trainerbackend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "subscription_purchases",
    indexes = {
        @Index(name = "idx_purchase_user", columnList = "user_id"),
        @Index(name = "idx_purchase_product", columnList = "subscription_product_id"),
        @Index(name = "idx_purchase_status", columnList = "status"),
        @Index(name = "idx_purchase_transaction", columnList = "transaction_id")
    }
)
public class SubscriptionPurchase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "subscription_product_id", nullable = false)
    private Long subscriptionProductId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_type", nullable = false)
    private UserType userType;

    @Column(name = "plan_name", length = 100, nullable = false)
    private String planName;

    @Column(name = "plan_code", length = 100, nullable = false)
    private String planCode;

    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price = BigDecimal.ZERO;

    @Column(name = "gst_amount", precision = 10, scale = 2)
    private BigDecimal gstAmount = BigDecimal.ZERO;

    @Column(name = "discount_amount", precision = 10, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "purchase_date")
    private LocalDateTime purchaseDate;

    @Column(name = "start_date")
    private LocalDateTime startDate;

    @Column(name = "expiry_date")
    private LocalDateTime expiryDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SubscriptionStatus status = SubscriptionStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    @Column(name = "transaction_id", length = 150)
    private String transactionId;

    @Column(name = "resume_limit")
    private Integer resumeLimit = 0;

    @Column(name = "resume_used")
    private Integer resumeUsed = 0;

    @Column(name = "job_post_limit")
    private Integer jobPostLimit = 0;

    @Column(name = "job_post_used")
    private Integer jobPostUsed = 0;

    @Column(name = "job_invite_limit")
    private Integer jobInviteLimit = 0;

    @Column(name = "job_invite_used")
    private Integer jobInviteUsed = 0;

    @Column(name = "profile_view_limit")
    private Integer profileViewLimit = 0;

    @Column(name = "profile_view_used")
    private Integer profileViewUsed = 0;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public SubscriptionPurchase() {
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        createdAt = now;
        updatedAt = now;

        if (status == null) {
            status = SubscriptionStatus.PENDING;
        }

        if (paymentStatus == null) {
            paymentStatus = PaymentStatus.PENDING;
        }

        if (price == null) price = BigDecimal.ZERO;
        if (gstAmount == null) gstAmount = BigDecimal.ZERO;
        if (discountAmount == null) discountAmount = BigDecimal.ZERO;
        if (totalAmount == null) totalAmount = BigDecimal.ZERO;

        if (resumeLimit == null) resumeLimit = 0;
        if (resumeUsed == null) resumeUsed = 0;
        if (jobPostLimit == null) jobPostLimit = 0;
        if (jobPostUsed == null) jobPostUsed = 0;
        if (jobInviteLimit == null) jobInviteLimit = 0;
        if (jobInviteUsed == null) jobInviteUsed = 0;
        if (profileViewLimit == null) profileViewLimit = 0;
        if (profileViewUsed == null) profileViewUsed = 0;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSubscriptionProductId() {
        return subscriptionProductId;
    }

    public void setSubscriptionProductId(Long subscriptionProductId) {
        this.subscriptionProductId = subscriptionProductId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public UserType getUserType() {
        return userType;
    }

    public void setUserType(UserType userType) {
        this.userType = userType;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public String getPlanCode() {
        return planCode;
    }

    public void setPlanCode(String planCode) {
        this.planCode = planCode;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getGstAmount() {
        return gstAmount;
    }

    public void setGstAmount(BigDecimal gstAmount) {
        this.gstAmount = gstAmount;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDateTime getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDateTime purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }

    public SubscriptionStatus getStatus() {
        return status;
    }

    public void setStatus(SubscriptionStatus status) {
        this.status = status;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public Integer getResumeLimit() {
        return resumeLimit;
    }

    public void setResumeLimit(Integer resumeLimit) {
        this.resumeLimit = resumeLimit;
    }

    public Integer getResumeUsed() {
        return resumeUsed;
    }

    public void setResumeUsed(Integer resumeUsed) {
        this.resumeUsed = resumeUsed;
    }

    public Integer getJobPostLimit() {
        return jobPostLimit;
    }

    public void setJobPostLimit(Integer jobPostLimit) {
        this.jobPostLimit = jobPostLimit;
    }

    public Integer getJobPostUsed() {
        return jobPostUsed;
    }

    public void setJobPostUsed(Integer jobPostUsed) {
        this.jobPostUsed = jobPostUsed;
    }

    public Integer getJobInviteLimit() {
        return jobInviteLimit;
    }

    public void setJobInviteLimit(Integer jobInviteLimit) {
        this.jobInviteLimit = jobInviteLimit;
    }

    public Integer getJobInviteUsed() {
        return jobInviteUsed;
    }

    public void setJobInviteUsed(Integer jobInviteUsed) {
        this.jobInviteUsed = jobInviteUsed;
    }

    public Integer getProfileViewLimit() {
        return profileViewLimit;
    }

    public void setProfileViewLimit(Integer profileViewLimit) {
        this.profileViewLimit = profileViewLimit;
    }

    public Integer getProfileViewUsed() {
        return profileViewUsed;
    }

    public void setProfileViewUsed(Integer profileViewUsed) {
        this.profileViewUsed = profileViewUsed;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public enum UserType {
        TRAINER, PARTNER, EMPLOYEE
    }

    public enum SubscriptionStatus {
        PENDING, ACTIVE, EXPIRED, CANCELLED, FAILED
    }

    public enum PaymentStatus {
        PENDING, PAID, FAILED, REFUNDED
    }
}
