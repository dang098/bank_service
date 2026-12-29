package com.example.bank_service.mapper;

import com.example.bank_service.DTO.request.RoleRequest;
import com.example.bank_service.DTO.response.RoleResponse;
import com.example.bank_service.Entity.Role;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RoleMapper {
    @Mapping(target = "permissions", ignore = true)
    Role toRole(RoleRequest request);

    RoleResponse toRoleResponse(Role role);
}
