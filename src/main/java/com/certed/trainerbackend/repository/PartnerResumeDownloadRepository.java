package com.certed.trainerbackend.repository;

import com.certed.trainerbackend.entity.PartnerResumeDownload;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartnerResumeDownloadRepository
        extends JpaRepository<PartnerResumeDownload, Long> {

    boolean existsByPartnerUserIdAndTrainerId(
        Long partnerUserId,
        Long trainerId
    );
}