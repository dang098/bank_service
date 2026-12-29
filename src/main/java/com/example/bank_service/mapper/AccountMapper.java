package com.example.bank_service.mapper;

import com.example.bank_service.DTO.request.AccountCreationRequest;
import com.example.bank_service.DTO.request.AccountPatchRequest;
import com.example.bank_service.DTO.response.AccountResponse;
import com.example.bank_service.Entity.Account;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AccountMapper {
    Account toAccount(AccountCreationRequest request);

    @Mapping(source = "customer.id", target = "customerId")
    AccountResponse toAccountResponse(Account account);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void patchAccount(@MappingTarget Account account, AccountPatchRequest request);
}
