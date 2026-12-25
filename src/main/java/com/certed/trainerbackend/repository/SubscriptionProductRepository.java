package com.certed.trainerbackend.repository;

import com.certed.trainerbackend.entity.SubscriptionProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionProductRepository
        extends JpaRepository<SubscriptionProduct, Long> {

    List<SubscriptionProduct> findByIsActiveTrue();

    List<SubscriptionProduct> findByUserType(
            SubscriptionProduct.UserType userType
    );

    List<SubscriptionProduct> findByUserTypeAndIsActiveTrue(
            SubscriptionProduct.UserType userType
    );

    Optional<SubscriptionProduct> findByCode(String code);

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, Long id);
}