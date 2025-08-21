package com.webflux.bank.customer.domain.customer.mapper;

import com.webflux.bank.customer.domain.customer.CustomerEntity;
import com.webflux.bank.customer.domain.customer.dto.CustomerDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE,
        componentModel = MappingConstants.ComponentModel.SPRING)
public interface CustomerEntityMapper {
    @Mapping(target = "company", source = "company")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "phoneNumber", source = "phone_number")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "transactionUuid", source = "transactionUuid")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "updatedAt", source = "updatedAt")
    CustomerDto toDto(CustomerEntity entity);
}