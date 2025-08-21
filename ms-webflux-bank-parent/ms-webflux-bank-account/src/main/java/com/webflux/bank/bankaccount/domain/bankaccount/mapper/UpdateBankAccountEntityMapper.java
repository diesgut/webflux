package com.webflux.bank.bankaccount.domain.bankaccount.mapper;

import com.webflux.bank.bankaccount.domain.bankaccount.BankAccountEntity;
import com.webflux.bank.bankaccount.domain.bankaccount.dto.UpdateBankAccountDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface UpdateBankAccountEntityMapper {
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(source = "customerUuid", target = "customer_uuid")
    @Mapping(source = "bank", target = "bank")
    @Mapping(source = "totalBalance", target = "total_balance")
    @Mapping(source = "status", target = "status")
    @Mapping(source = "accountNumber", target = "account_number")
    BankAccountEntity partialUpdate(UpdateBankAccountDto dto, @MappingTarget BankAccountEntity entity);
}
