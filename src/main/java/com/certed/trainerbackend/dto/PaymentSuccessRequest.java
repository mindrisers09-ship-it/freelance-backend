package com.certed.trainerbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentSuccessRequest {

    private Long purchaseId;

    private String transactionId;

    private String paymentMethod;
}