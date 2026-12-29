package com.example.bank_service.mapper;

import com.example.bank_service.DTO.request.PermissionRequest;
import com.example.bank_service.DTO.response.PermissionResponse;
import com.example.bank_service.Entity.Permission;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PermissionMapper {
    Permission toPermission(PermissionRequest request);

    PermissionResponse toPermissionResponse(Permission permission);
}
