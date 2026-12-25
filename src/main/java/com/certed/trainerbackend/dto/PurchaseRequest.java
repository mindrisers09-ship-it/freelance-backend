package com.certed.trainerbackend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseRequest {

    @NotNull(message = "Product ID is required")
    private Long productId;

    @Size(max = 50, message = "Payment method cannot exceed 50 characters")
    private String paymentMethod;
}