
package com.certed.trainerbackend.service;

import com.certed.trainerbackend.dto.SubscriptionUsageRequest;
import com.certed.trainerbackend.dto.SubscriptionUsageResponse;
import com.certed.trainerbackend.entity.SubscriptionPurchase;
import com.certed.trainerbackend.entity.SubscriptionUsage;
import com.certed.trainerbackend.exception.QuotaExceededException;
import com.certed.trainerbackend.repository.SubscriptionPurchaseRepository;
import com.certed.trainerbackend.repository.SubscriptionUsageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SubscriptionUsageService {

    private final SubscriptionUsageRepository usageRepository;
    private final SubscriptionPurchaseRepository purchaseRepository;

    public SubscriptionUsageResponse create(SubscriptionUsageRequest request) {
        if (request == null) {
            throw new RuntimeException("Usage request is required");
        }

        if (request.getSubscriptionPurchaseId() == null) {
            throw new RuntimeException("Subscription purchase ID is required");
        }

        String featureCode = normalizeFeatureCode(request.getFeatureCode());

        SubscriptionPurchase purchase = purchaseRepository
                .findById(request.getSubscriptionPurchaseId())
                .orElseThrow(() ->
                        new RuntimeException("Subscription purchase not found"));

        boolean exists = usageRepository
                .existsBySubscriptionPurchase_IdAndFeatureCode(
                        purchase.getId(), featureCode);

        if (exists) {
            throw new RuntimeException(
                    "Usage already exists for feature: " + featureCode);
        }

        Long userId = request.getUserId();

        if (userId == null) {
            userId = purchase.getUserId();
        }

        if (userId == null) {
            throw new RuntimeException("User ID is required");
        }

        SubscriptionPurchase.UserType userType = request.getUserType();

        if (userType == null) {
            userType = purchase.getUserType();
        }

        if (userType == null) {
            throw new RuntimeException("User type is required");
        }

        int usedCount = request.getUsedCount() == null
                ? 0 : request.getUsedCount();

        int allowedLimit = request.getAllowedLimit() == null
                ? 0 : request.getAllowedLimit();

        if (usedCount < 0) {
            throw new RuntimeException("Used count cannot be negative");
        }

        if (allowedLimit < 0) {
            throw new RuntimeException("Allowed limit cannot be negative");
        }

        if (usedCount > allowedLimit) {
            throw new RuntimeException(
                    "Used count cannot be greater than allowed limit");
        }

        SubscriptionUsage usage = new SubscriptionUsage();
        usage.setSubscriptionPurchase(purchase);
        usage.setUserId(userId);
        usage.setUserType(userType);
        usage.setFeatureCode(featureCode);
        usage.setUsedCount(usedCount);
        usage.setAllowedLimit(allowedLimit);

        return toResponse(usageRepository.save(usage));
    }

    @Transactional(readOnly = true)
    public SubscriptionUsageResponse getById(Long id) {
        SubscriptionUsage usage = usageRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Subscription usage not found"));

        return toResponse(usage);
    }

    @Transactional(readOnly = true)
    public List<SubscriptionUsageResponse> getAll() {
        return usageRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SubscriptionUsageResponse> getByPurchase(Long purchaseId) {
        return usageRepository.findBySubscriptionPurchase_Id(purchaseId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SubscriptionUsageResponse> getByUser(
            Long userId,
            SubscriptionPurchase.UserType userType) {

        return usageRepository.findByUserIdAndUserType(userId, userType)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
public SubscriptionUsageResponse getActiveFeatureUsage(
        Long userId,
        SubscriptionPurchase.UserType userType,
        String featureCode) {

    String code = normalizeFeatureCode(featureCode);

    List<SubscriptionUsage> usages =
            usageRepository.findActiveUsage(userId, userType, code);

    if (usages.isEmpty()) {
        throw new RuntimeException("Active subscription usage not found");
    }

    int totalUsed = usages.stream()
            .mapToInt(u -> u.getUsedCount() == null ? 0 : u.getUsedCount())
            .sum();

    int totalLimit = usages.stream()
            .mapToInt(u -> u.getAllowedLimit() == null ? 0 : u.getAllowedLimit())
            .sum();

    SubscriptionUsageResponse response = toResponse(usages.get(0));

    response.setUsedCount(totalUsed);
    response.setAllowedLimit(totalLimit);
    response.setRemainingCount(Math.max(totalLimit - totalUsed, 0));
    response.setLimitReached(totalLimit > 0 && totalUsed >= totalLimit);

    return response;
}
    @Transactional(readOnly = true)
public boolean canUseFeature(
        Long userId,
        SubscriptionPurchase.UserType userType,
        String featureCode) {

    String code = normalizeFeatureCode(featureCode);

    List<SubscriptionUsage> usages =
            usageRepository.findActiveUsage(userId, userType, code);

    if (usages.isEmpty()) {
        return false;
    }

    int totalUsed = usages.stream()
            .mapToInt(u -> u.getUsedCount() == null ? 0 : u.getUsedCount())
            .sum();

    int totalLimit = usages.stream()
            .mapToInt(u -> u.getAllowedLimit() == null ? 0 : u.getAllowedLimit())
            .sum();

    return totalLimit > 0 && totalUsed < totalLimit;
}
    /**
     * Increments usage while locking the active usage row.
     * The repository must define findActiveUsageForUpdate().
     */
    @Transactional(noRollbackFor = QuotaExceededException.class)
public SubscriptionUsageResponse incrementUsage(
        Long userId,
        SubscriptionPurchase.UserType userType,
        String featureCode) {

    String code = normalizeFeatureCode(featureCode);

    List<SubscriptionUsage> usages =
            usageRepository.findActiveUsageForUpdate(userId, userType, code);

    if (usages.isEmpty()) {
        throw new QuotaExceededException(
                getFeatureName(code)
                        + " is not available in your current plan. "
                        + "Please upgrade your plan."
        );
    }

    for (SubscriptionUsage usage : usages) {

        int used = usage.getUsedCount() == null
                ? 0 : usage.getUsedCount();

        int limit = usage.getAllowedLimit() == null
                ? 0 : usage.getAllowedLimit();

        if (used < limit) {
            usage.setUsedCount(used + 1);
            usageRepository.save(usage);

            return getActiveFeatureUsage(userId, userType, code);
        }
    }

    throw new QuotaExceededException(
            getFeatureName(code)
                    + " limit reached. Please upgrade your plan."
    );
}
    public SubscriptionUsageResponse decrementUsage(
        Long userId,
        SubscriptionPurchase.UserType userType,
        String featureCode) {

    String code = normalizeFeatureCode(featureCode);

    List<SubscriptionUsage> usages =
            usageRepository.findActiveUsageForUpdate(userId, userType, code);

    for (SubscriptionUsage usage : usages) {

        int used = usage.getUsedCount() == null
                ? 0 : usage.getUsedCount();

        if (used > 0) {
            usage.setUsedCount(used - 1);
            usageRepository.save(usage);

            return getActiveFeatureUsage(userId, userType, code);
        }
    }

    throw new RuntimeException("No usage available to decrement");
}
    public SubscriptionUsageResponse resetUsage(Long usageId) {
        SubscriptionUsage usage = usageRepository.findById(usageId)
                .orElseThrow(() ->
                        new RuntimeException("Subscription usage not found"));

        usage.setUsedCount(0);

        return toResponse(usageRepository.save(usage));
    }

    public SubscriptionUsageResponse updateLimit(
            Long usageId,
            Integer newLimit) {

        if (newLimit == null || newLimit < 0) {
            throw new RuntimeException("Invalid usage limit");
        }

        SubscriptionUsage usage = usageRepository.findById(usageId)
                .orElseThrow(() ->
                        new RuntimeException("Subscription usage not found"));

        int used = usage.getUsedCount() == null
                ? 0 : usage.getUsedCount();

        if (newLimit < used) {
            throw new RuntimeException(
                    "New limit cannot be less than used count");
        }

        usage.setAllowedLimit(newLimit);

        return toResponse(usageRepository.save(usage));
    }

    public void delete(Long id) {
        if (!usageRepository.existsById(id)) {
            throw new RuntimeException("Subscription usage not found");
        }

        usageRepository.deleteById(id);
    }

    public void initializeUsage(
            SubscriptionPurchase purchase,
            Integer jobPostLimit,
            Integer jobInviteLimit,
            Integer resumeDownloadLimit,
            Integer profileViewLimit) {

        if (purchase == null) {
            throw new RuntimeException("Subscription purchase is required");
        }

        createIfNotExists(purchase, "JOB_POST", jobPostLimit);
        createIfNotExists(purchase, "JOB_INVITE", jobInviteLimit);
        createIfNotExists(purchase, "RESUME_DOWNLOAD", resumeDownloadLimit);
        createIfNotExists(purchase, "PROFILE_VIEW", profileViewLimit);
    }

    private void createIfNotExists(
            SubscriptionPurchase purchase,
            String featureCode,
            Integer allowedLimit) {

        String code = normalizeFeatureCode(featureCode);

        boolean exists = usageRepository
                .existsBySubscriptionPurchase_IdAndFeatureCode(
                        purchase.getId(), code);

        if (exists) {
            return;
        }

        SubscriptionUsage usage = new SubscriptionUsage();
        usage.setSubscriptionPurchase(purchase);
        usage.setUserId(purchase.getUserId());
        usage.setUserType(purchase.getUserType());
        usage.setFeatureCode(code);
        usage.setUsedCount(0);
        usage.setAllowedLimit(
                allowedLimit == null ? 0 : Math.max(allowedLimit, 0));

        usageRepository.save(usage);
    }

    private String normalizeFeatureCode(String featureCode) {
        if (featureCode == null || featureCode.trim().isEmpty()) {
            throw new RuntimeException("Feature code is required");
        }

        return featureCode.trim().toUpperCase();
    }

    private String getFeatureName(String code) {
        return switch (code) {
            case "JOB_POST" -> "Job post";
            case "JOB_INVITE" -> "Job invite";
            case "RESUME_DOWNLOAD" -> "Resume download";
            case "PROFILE_VIEW" -> "Profile view";
            default -> code.replace("_", " ").toLowerCase();
        };
    }

    private SubscriptionUsageResponse toResponse(SubscriptionUsage usage) {
        int used = usage.getUsedCount() == null
                ? 0 : usage.getUsedCount();

        int limit = usage.getAllowedLimit() == null
                ? 0 : usage.getAllowedLimit();

        int remaining = Math.max(limit - used, 0);

        Long purchaseId = usage.getSubscriptionPurchase() == null
                ? null : usage.getSubscriptionPurchase().getId();

        return SubscriptionUsageResponse.builder()
                .id(usage.getId())
                .subscriptionPurchaseId(purchaseId)
                .userId(usage.getUserId())
                .userType(usage.getUserType())
                .featureCode(usage.getFeatureCode())
                .usedCount(used)
                .allowedLimit(limit)
                .remainingCount(remaining)
                .limitReached(limit > 0 && used >= limit)
                .createdAt(usage.getCreatedAt())
                .updatedAt(usage.getUpdatedAt())
                .build();
    }
}
