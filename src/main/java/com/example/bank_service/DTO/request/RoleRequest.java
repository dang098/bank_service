package com.example.bank_service.DTO.request;

import java.util.Set;

public record RoleRequest(String name, String description, Set<String> permissions) {}
