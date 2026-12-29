package com.example.bank_service.DTO.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserCreationRequest(
        @NotBlank(message = "USERNAME_INVALID") @Size(min = 2, max = 20, message = "USERNAME_INVALID") String userName,
        @NotBlank(message = "PASSWORD_INVALID") @Size(min = 6, max = 20, message = "PASSWORD_INVALID") String password,
        String customerId) {}
