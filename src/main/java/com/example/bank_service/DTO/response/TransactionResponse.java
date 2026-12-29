package com.example.bank_service.DTO.response;

import com.example.bank_service.enums.TransactionStatus;
import com.example.bank_service.enums.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        String id,
        String refCode,
        TransactionType transactionType,
        TransactionStatus status,
        String fromAccNum,
        String toAccNum,
        BigDecimal amount,
        String description,
        LocalDateTime createdAt) {}
