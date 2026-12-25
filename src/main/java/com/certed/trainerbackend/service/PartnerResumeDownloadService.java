package com.certed.trainerbackend.service;

import com.certed.trainerbackend.entity.PartnerResumeDownload;
import com.certed.trainerbackend.entity.SubscriptionPurchase;
import com.certed.trainerbackend.exception.QuotaExceededException;
import com.certed.trainerbackend.repository.PartnerResumeDownloadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PartnerResumeDownloadService {

    private final PartnerResumeDownloadRepository downloadRepository;
    private final SubscriptionUsageService subscriptionUsageService;

    @Transactional
    public boolean recordDownload(Long partnerUserId, Long trainerId) {

        if (partnerUserId == null || trainerId == null) {
            throw new IllegalArgumentException(
                "Partner user ID and trainer ID are required."
            );
        }

        // A repeat download must not consume quota again.
        if (downloadRepository.existsByPartnerUserIdAndTrainerId(
                partnerUserId, trainerId)) {
            return false;
        }

        boolean canDownload = subscriptionUsageService.canUseFeature(
            partnerUserId,
            SubscriptionPurchase.UserType.PARTNER,
            "RESUME_DOWNLOAD"
        );

        if (!canDownload) {
            throw new QuotaExceededException(
                "Resume download limit reached or no active plan is available. "
                    + "Please upgrade your plan."
            );
        }

        PartnerResumeDownload download = new PartnerResumeDownload();
        download.setPartnerUserId(partnerUserId);
        download.setTrainerId(trainerId);

        // Save tracking and usage in one transaction.
        downloadRepository.saveAndFlush(download);

        subscriptionUsageService.incrementUsage(
            partnerUserId,
            SubscriptionPurchase.UserType.PARTNER,
            "RESUME_DOWNLOAD"
        );

        return true;
    }
}