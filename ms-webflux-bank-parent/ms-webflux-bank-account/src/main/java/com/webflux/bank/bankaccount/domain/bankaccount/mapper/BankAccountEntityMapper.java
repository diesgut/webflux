package com.webflux.bank.bankaccount.domain.bankaccount.mapper;

import com.webflux.bank.bankaccount.domain.bankaccount.BankAccountEntity;
import com.webflux.bank.bankaccount.domain.bankaccount.dto.BankAccountDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface BankAccountEntityMapper {
    @Mapping(target = "customerUuid", source = "customer_uuid")
    @Mapping(target = "bank", source = "bank")
    @Mapping(target = "totalBalance", source = "total_balance")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "transactionUuid", source = "transactionUuid")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "updatedAt", source = "updatedAt")
    @Mapping(target = "accountNumber", source = "account_number")
    BankAccountDto toDto(BankAccountEntity bankAccountEntity);
}