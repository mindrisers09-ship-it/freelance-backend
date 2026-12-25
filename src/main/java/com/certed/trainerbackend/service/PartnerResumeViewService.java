
package com.certed.trainerbackend.service;

import com.certed.trainerbackend.entity.PartnerResumeView;
import com.certed.trainerbackend.entity.SubscriptionPurchase;
import com.certed.trainerbackend.exception.QuotaExceededException;
import com.certed.trainerbackend.repository.PartnerResumeViewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PartnerResumeViewService {

    private final PartnerResumeViewRepository resumeViewRepository;
    private final SubscriptionUsageService subscriptionUsageService;

    @Transactional
    public boolean recordProfileView(Long partnerUserId, Long trainerId) {

        if (partnerUserId == null || trainerId == null) {
            throw new IllegalArgumentException(
                "Partner user ID and trainer ID are required."
            );
        }

        // A previously recorded view must not consume quota again.
        if (resumeViewRepository
                .existsByPartnerUserIdAndTrainerId(partnerUserId, trainerId)) {
            return false;
        }

        boolean canView = subscriptionUsageService.canUseFeature(
            partnerUserId,
            SubscriptionPurchase.UserType.PARTNER,
            "PROFILE_VIEW"
        );

        if (!canView) {
            throw new QuotaExceededException(
                "Profile view limit reached or no active plan is available. "
                    + "Please upgrade your plan."
            );
        }

        PartnerResumeView view = new PartnerResumeView();
        view.setPartnerUserId(partnerUserId);
        view.setTrainerId(trainerId);

        resumeViewRepository.saveAndFlush(view);

        subscriptionUsageService.incrementUsage(
            partnerUserId,
            SubscriptionPurchase.UserType.PARTNER,
            "PROFILE_VIEW"
        );

        return true;
    }

    
@Transactional(readOnly = true)
public java.util.List<PartnerResumeView> getRecentProfileViews(
        Long partnerUserId) {

    if (partnerUserId == null) {
        throw new IllegalArgumentException(
                "Partner user ID is required."
        );
    }

    return resumeViewRepository
            .findAllByPartnerUserIdOrderByViewedAtDesc(partnerUserId);
}


    @Transactional(readOnly = true)
    public long countUniqueProfileViews(Long partnerUserId) {
        return resumeViewRepository.countByPartnerUserId(partnerUserId);
    }
}
