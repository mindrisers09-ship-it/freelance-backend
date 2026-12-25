package com.certed.trainerbackend.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmPaymentRequest {

    private boolean success;

    @Size(max = 150, message = "Transaction ID cannot exceed 150 characters")
    private String transactionId;

    @Size(max = 50, message = "Payment method cannot exceed 50 characters")
    private String paymentMethod;
}