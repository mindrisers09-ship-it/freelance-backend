package com.certed.trainerbackend.dto;

import com.certed.trainerbackend.entity.SubscriptionProduct;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionProductRequest {

    private String name;

    private String code;

    private SubscriptionProduct.UserType userType;

    private String featureCode;

    private String description;

    private Boolean isActive;

    private BigDecimal price;

    private Integer resumeLimit;

    private Integer validityDays;

    private Integer jobPostLimit;

    private Integer jobInviteLimit;

    private Integer profileViewLimit;
}