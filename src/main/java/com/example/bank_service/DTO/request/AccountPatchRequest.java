package com.example.bank_service.DTO.request;

import com.example.bank_service.enums.AccountStatus;

public record AccountPatchRequest(AccountStatus status) {}
