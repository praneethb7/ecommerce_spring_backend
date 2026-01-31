package com.example.ecommerce.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreatePaymentRequest {

    @NotNull
    private Long orderId;

    @Min(1)
    private Double amount;

    @NotBlank
    private String method; // Added payment method field (e.g., "CREDIT_CARD", "DEBIT_CARD", "UPI", etc.)
}