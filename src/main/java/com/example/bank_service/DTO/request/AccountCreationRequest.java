package com.example.bank_service.DTO.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AccountCreationRequest(
        @NotBlank(message = "ACCOUNT_NUMBER_INVALID") @Size(min = 8, max = 15, message = "ACCOUNT_NUMBER_INVALID")
                String accNum,
        @NotBlank(message = "CUSTOMER_ID_INVALID") String customerId) {}
