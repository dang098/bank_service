package com.example.bank_service.mapper;

import com.example.bank_service.DTO.request.CustomerCreationRequest;
import com.example.bank_service.DTO.request.CustomerPatchRequest;
import com.example.bank_service.DTO.response.CustomerResponse;
import com.example.bank_service.Entity.Customer;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CustomerMapper {
    Customer toCustomer(CustomerCreationRequest request);

    CustomerResponse toCustomerResponse(Customer customer);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void patchCustomer(@MappingTarget Customer customer, CustomerPatchRequest request);
}
