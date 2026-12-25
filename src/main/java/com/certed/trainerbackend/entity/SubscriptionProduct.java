
package com.certed.trainerbackend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "subscription_products",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_subscription_product_code",
            columnNames = "code"
        )
    }
)
public class SubscriptionProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Column(name = "code", length = 100, nullable = false, unique = true)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_type", nullable = false)
    private UserType userType;

    @Column(name = "feature_code", length = 100)
    private String featureCode;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price = BigDecimal.ZERO;

    @Column(name = "resume_limit")
    private Integer resumeLimit = 0;

    @Column(name = "validity_days")
    private Integer validityDays = 30;

    @Column(name = "job_post_limit")
    private Integer jobPostLimit = 0;

    @Column(name = "job_invite_limit")
    private Integer jobInviteLimit = 0;

    @Column(name = "profile_view_limit")
    private Integer profileViewLimit = 0;

    public SubscriptionProduct() {
    }

    public SubscriptionProduct(
            Long id,
            String name,
            String code,
            UserType userType,
            String featureCode,
            String description,
            Boolean isActive,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            BigDecimal price,
            Integer resumeLimit,
            Integer validityDays,
            Integer jobPostLimit,
            Integer jobInviteLimit,
            Integer profileViewLimit
    ) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.userType = userType;
        this.featureCode = featureCode;
        this.description = description;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.price = price;
        this.resumeLimit = resumeLimit;
        this.validityDays = validityDays;
        this.jobPostLimit = jobPostLimit;
        this.jobInviteLimit = jobInviteLimit;
        this.profileViewLimit = profileViewLimit;
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        createdAt = now;
        updatedAt = now;

        if (isActive == null) isActive = true;
        if (price == null) price = BigDecimal.ZERO;
        if (resumeLimit == null) resumeLimit = 0;
        if (validityDays == null) validityDays = 30;
        if (jobPostLimit == null) jobPostLimit = 0;
        if (jobInviteLimit == null) jobInviteLimit = 0;
        if (profileViewLimit == null) profileViewLimit = 0;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum UserType {
        TRAINER,
        PARTNER,
        EMPLOYEE
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public UserType getUserType() { return userType; }
    public void setUserType(UserType userType) { this.userType = userType; }

    public String getFeatureCode() { return featureCode; }
    public void setFeatureCode(String featureCode) { this.featureCode = featureCode; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getResumeLimit() { return resumeLimit; }
    public void setResumeLimit(Integer resumeLimit) { this.resumeLimit = resumeLimit; }

    public Integer getValidityDays() { return validityDays; }
    public void setValidityDays(Integer validityDays) { this.validityDays = validityDays; }

    public Integer getJobPostLimit() { return jobPostLimit; }
    public void setJobPostLimit(Integer jobPostLimit) { this.jobPostLimit = jobPostLimit; }

    public Integer getJobInviteLimit() { return jobInviteLimit; }
    public void setJobInviteLimit(Integer jobInviteLimit) { this.jobInviteLimit = jobInviteLimit; }

    public Integer getProfileViewLimit() { return profileViewLimit; }
    public void setProfileViewLimit(Integer profileViewLimit) { this.profileViewLimit = profileViewLimit; }
}