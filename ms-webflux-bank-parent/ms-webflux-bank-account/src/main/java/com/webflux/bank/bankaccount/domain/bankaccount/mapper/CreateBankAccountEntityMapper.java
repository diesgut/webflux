package com.webflux.bank.bankaccount.domain.bankaccount.mapper;

import com.webflux.bank.bankaccount.domain.bankaccount.BankAccountEntity;
import com.webflux.bank.bankaccount.domain.bankaccount.dto.CreateBankAccountDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface CreateBankAccountEntityMapper {
    @Mapping(target = "customer_uuid", source = "customerUuid")
    @Mapping(target = "bank", source = "bank")
    @Mapping(target = "total_balance", source = "totalBalance")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "account_number", source = "accountNumber")
    BankAccountEntity toEntity(CreateBankAccountDto dto);

    @Mapping(target = "customerUuid", source = "customer_uuid")
    @Mapping(target = "bank", source = "bank")
    @Mapping(target = "totalBalance", source = "total_balance")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "accountNumber", source = "account_number")
    CreateBankAccountDto toDto(BankAccountEntity entity);
}