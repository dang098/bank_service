package com.example.bank_service.mapper;

import com.example.bank_service.DTO.request.UserCreationRequest;
import com.example.bank_service.DTO.response.UserResponse;
import com.example.bank_service.Entity.User;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {
    User toUser(UserCreationRequest request);

    @Mapping(source = "customer.id", target = "customerId")
    UserResponse toUserResponse(User user);
}
