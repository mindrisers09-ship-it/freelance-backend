
package com.certed.trainerbackend.repository;

import com.certed.trainerbackend.entity.PartnerResumeView;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PartnerResumeViewRepository
        extends JpaRepository<PartnerResumeView, Long> {

    long countByPartnerUserId(Long partnerUserId);

    boolean existsByPartnerUserIdAndTrainerId(
            Long partnerUserId,
            Long trainerId
    );

    Optional<PartnerResumeView> findByPartnerUserIdAndTrainerId(
            Long partnerUserId,
            Long trainerId
    );

    List<PartnerResumeView>
    findAllByPartnerUserIdOrderByViewedAtDesc(
            Long partnerUserId
    );
}
