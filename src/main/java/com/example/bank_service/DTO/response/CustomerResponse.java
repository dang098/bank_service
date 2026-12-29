package com.example.bank_service.DTO.response;

import com.example.bank_service.enums.CustomerStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record CustomerResponse(
        String id,
        String cifNumber,
        String ownerName,
        LocalDate dob,
        String phone,
        String email,
        String nationalId,
        CustomerStatus status,
        LocalDateTime createdAt) {}
