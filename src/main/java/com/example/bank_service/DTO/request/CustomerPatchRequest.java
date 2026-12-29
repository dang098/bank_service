package com.example.bank_service.DTO.request;

import com.example.bank_service.enums.CustomerStatus;
import com.example.bank_service.validator.DobConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CustomerPatchRequest(
        @Size(min = 2, max = 50, message = "OWNER_NAME_INVALID") String ownerName,
        @DobConstraint LocalDate dob,
        @Size(min = 10, max = 11, message = "PHONE_INVALID") String phone,
        @Email(message = "EMAIL_INVALID") String email,
        CustomerStatus status) {}
