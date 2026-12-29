package com.example.bank_service.mapper;

import com.example.bank_service.DTO.response.TransactionResponse;
import com.example.bank_service.Entity.Transaction;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TransactionMapper {
    @Mapping(source = "fromAccount.accNum", target = "fromAccNum")
    @Mapping(source = "toAccount.accNum", target = "toAccNum")
    TransactionResponse toTransactionResponse(Transaction transaction);
}
