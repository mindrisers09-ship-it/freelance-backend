
package com.certed.trainerbackend.repository;

import com.certed.trainerbackend.entity.CompanyDetails;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CompanyDetailsRepository
        extends JpaRepository<CompanyDetails, Long> {

    Optional<CompanyDetails> findByPartner_Id(Long partnerId);

    boolean existsByPartner_Id(Long partnerId);

    void deleteByPartner_Id(Long partnerId);
}
