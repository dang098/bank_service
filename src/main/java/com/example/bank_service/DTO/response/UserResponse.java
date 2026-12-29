package com.example.bank_service.DTO.response;

import java.time.LocalDate;
import java.util.Set;

public record UserResponse(String id, String userName, Set<RoleResponse> roles, String customerId, LocalDate creatAt) {}
