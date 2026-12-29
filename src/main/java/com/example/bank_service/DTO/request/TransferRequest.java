package com.example.bank_service.DTO.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record TransferRequest(
        @NotBlank(message = "ACCOUNT_NUMBER_INVALID") String fromAccNum,
        @NotBlank(message = "ACCOUNT_NUMBER_INVALID") String toAccNum,
        @NotNull(message = "INVALID_AMOUNT") @Positive(message = "INVALID_AMOUNT") BigDecimal amount,
        String description) {}
