package com.certed.trainerbackend.service.impl;

import com.certed.trainerbackend.dto.SubscriptionProductRequest;
import com.certed.trainerbackend.entity.SubscriptionProduct;
import com.certed.trainerbackend.repository.SubscriptionProductRepository;
import com.certed.trainerbackend.service.SubscriptionProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class SubscriptionProductServiceImpl
        implements SubscriptionProductService {

    private final SubscriptionProductRepository repository;

    public SubscriptionProductServiceImpl(
            SubscriptionProductRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public SubscriptionProduct create(
            SubscriptionProductRequest request
    ) {

        validateRequest(request);

        if (repository.existsByCode(request.getCode())) {
            throw new RuntimeException(
                    "Subscription product code already exists: "
                            + request.getCode()
            );
        }

        SubscriptionProduct product = new SubscriptionProduct();

        mapRequestToEntity(request, product);

        return repository.save(product);
    }

    @Override
    public SubscriptionProduct update(
            Long id,
            SubscriptionProductRequest request
    ) {

        validateRequest(request);

        SubscriptionProduct product = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Subscription product not found with id: " + id
                        )
                );

        if (repository.existsByCodeAndIdNot(
                request.getCode(),
                id
        )) {
            throw new RuntimeException(
                    "Subscription product code already exists: "
                            + request.getCode()
            );
        }

        mapRequestToEntity(request, product);

        return repository.save(product);
    }

    @Override
    @Transactional(readOnly = true)
    public SubscriptionProduct getById(Long id) {

        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Subscription product not found with id: " + id
                        )
                );
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionProduct> getAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionProduct> getActive() {
        return repository.findByIsActiveTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionProduct> getByUserType(
            SubscriptionProduct.UserType userType
    ) {

        return repository.findByUserType(userType);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionProduct> getActiveByUserType(
            SubscriptionProduct.UserType userType
    ) {

        return repository.findByUserTypeAndIsActiveTrue(userType);
    }

    @Override
    public void delete(Long id) {

        SubscriptionProduct product = getById(id);

        repository.delete(product);
    }

    @Override
    public SubscriptionProduct activate(Long id) {

        SubscriptionProduct product = getById(id);

        product.setIsActive(true);

        return repository.save(product);
    }

    @Override
    public SubscriptionProduct deactivate(Long id) {

        SubscriptionProduct product = getById(id);

        product.setIsActive(false);

        return repository.save(product);
    }

    private void mapRequestToEntity(
            SubscriptionProductRequest request,
            SubscriptionProduct product
    ) {

        product.setName(request.getName());
        product.setCode(request.getCode());
        product.setUserType(request.getUserType());
        product.setFeatureCode(request.getFeatureCode());
        product.setDescription(request.getDescription());

        product.setIsActive(
                request.getIsActive() != null
                        ? request.getIsActive()
                        : true
        );

        product.setPrice(
                request.getPrice() != null
                        ? request.getPrice()
                        : BigDecimal.ZERO
        );

        product.setResumeLimit(
                request.getResumeLimit() != null
                        ? request.getResumeLimit()
                        : 0
        );

        product.setValidityDays(
                request.getValidityDays() != null
                        ? request.getValidityDays()
                        : 30
        );

        product.setJobPostLimit(
                request.getJobPostLimit() != null
                        ? request.getJobPostLimit()
                        : 0
        );

        product.setJobInviteLimit(
                request.getJobInviteLimit() != null
                        ? request.getJobInviteLimit()
                        : 0
        );

        product.setProfileViewLimit(
                request.getProfileViewLimit() != null
                        ? request.getProfileViewLimit()
                        : 0
        );
    }

    private void validateRequest(
            SubscriptionProductRequest request
    ) {

        if (request == null) {
            throw new RuntimeException(
                    "Subscription product request cannot be null"
            );
        }

        if (request.getName() == null ||
                request.getName().trim().isEmpty()) {

            throw new RuntimeException(
                    "Subscription product name is required"
            );
        }

        if (request.getCode() == null ||
                request.getCode().trim().isEmpty()) {

            throw new RuntimeException(
                    "Subscription product code is required"
            );
        }

        if (request.getUserType() == null) {

            throw new RuntimeException(
                    "User type is required"
            );
        }

        if (request.getPrice() != null &&
                request.getPrice().compareTo(BigDecimal.ZERO) < 0) {

            throw new RuntimeException(
                    "Price cannot be negative"
            );
        }

        if (request.getValidityDays() != null &&
                request.getValidityDays() < 1) {

            throw new RuntimeException(
                    "Validity days must be greater than 0"
            );
        }

        if (request.getResumeLimit() != null &&
                request.getResumeLimit() < 0) {

            throw new RuntimeException(
                    "Resume limit cannot be negative"
            );
        }

        if (request.getJobPostLimit() != null &&
                request.getJobPostLimit() < 0) {

            throw new RuntimeException(
                    "Job post limit cannot be negative"
            );
        }

        if (request.getJobInviteLimit() != null &&
                request.getJobInviteLimit() < 0) {

            throw new RuntimeException(
                    "Job invite limit cannot be negative"
            );
        }

        if (request.getProfileViewLimit() != null &&
                request.getProfileViewLimit() < 0) {

            throw new RuntimeException(
                    "Profile view limit cannot be negative"
            );
        }
    }
}