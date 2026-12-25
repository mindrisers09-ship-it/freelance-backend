package com.certed.trainerbackend.service;

import com.certed.trainerbackend.dto.SubscriptionProductRequest;
import com.certed.trainerbackend.entity.SubscriptionProduct;

import java.util.List;

public interface SubscriptionProductService {

    SubscriptionProduct create(
            SubscriptionProductRequest request
    );

    SubscriptionProduct update(
            Long id,
            SubscriptionProductRequest request
    );

    SubscriptionProduct getById(Long id);

    List<SubscriptionProduct> getAll();

    List<SubscriptionProduct> getActive();

    List<SubscriptionProduct> getByUserType(
            SubscriptionProduct.UserType userType
    );

    List<SubscriptionProduct> getActiveByUserType(
            SubscriptionProduct.UserType userType
    );

    void delete(Long id);

    SubscriptionProduct activate(Long id);

    SubscriptionProduct deactivate(Long id);
}