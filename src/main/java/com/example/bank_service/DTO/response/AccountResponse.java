package com.example.bank_service.DTO.response;

import com.example.bank_service.enums.AccountStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public record AccountResponse(
        String id, String accNum, BigDecimal balance, AccountStatus status, LocalDate creatAt, String customerId) {}
