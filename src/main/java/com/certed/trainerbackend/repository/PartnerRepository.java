
package com.certed.trainerbackend.repository;

import com.certed.trainerbackend.entity.Partner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;






import java.util.Optional;

@Repository
public interface PartnerRepository extends JpaRepository<Partner, Long> {

    Optional<Partner> findByEmail(String email);

    Optional<Partner> findByEmailIgnoreCase(String email);

     boolean existsByEmailIgnoreCase(String email);

}


