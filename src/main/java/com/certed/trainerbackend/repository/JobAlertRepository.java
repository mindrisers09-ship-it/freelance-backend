
package com.certed.trainerbackend.repository;

import com.certed.trainerbackend.entity.JobAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobAlertRepository
        extends JpaRepository<JobAlert, Long> {

    // Get alerts belonging to one partner
    List<JobAlert> findByPartnerIdOrderByCreatedAtDesc(
            Long partnerId
    );

    // Find one alert belonging to a specific partner
    Optional<JobAlert> findByIdAndPartnerId(
            Long id,
            Long partnerId
    );

    // Get active alerts belonging to one partner
    List<JobAlert> findByPartnerIdAndActiveTrue(
            Long partnerId
    );
}
