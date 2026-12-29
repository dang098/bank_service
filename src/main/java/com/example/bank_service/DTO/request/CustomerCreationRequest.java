package com.example.bank_service.DTO.request;

import com.example.bank_service.validator.DobConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CustomerCreationRequest(
        @NotBlank(message = "OWNER_NAME_INVALID") @Size(min = 2, max = 50, message = "OWNER_NAME_INVALID")
                String ownerName,
        @NotNull(message = "DOB_INVALID") @DobConstraint LocalDate dob,
        @NotBlank(message = "PHONE_INVALID") @Size(min = 10, max = 11, message = "PHONE_INVALID") String phone,
        @NotBlank(message = "EMAIL_INVALID") @Email(message = "EMAIL_INVALID") String email,
        @NotBlank(message = "NATIONAL_ID_INVALID") @Size(min = 9, max = 12, message = "NATIONAL_ID_INVALID")
                String nationalId) {}
