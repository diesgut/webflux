package com.webflux.bank.customer.domain.customer.mapper;

import com.webflux.bank.customer.domain.customer.CustomerEntity;
import com.webflux.bank.customer.domain.customer.dto.CreateCustomerDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface CreateCustomerEntityMapper {
    @Mapping(source = "person.id", target = "person_id")
    @Mapping(source = "company", target = "company")
    @Mapping(source = "phoneNumber", target = "phone_number")
    @Mapping(source = "status", target = "status")
    CustomerEntity toEntity(CreateCustomerDto dto);

    @Mapping(source = "company", target = "company")
    @Mapping(source = "phone_number", target = "phoneNumber")
    @Mapping(source = "status", target = "status")
    CreateCustomerDto toDto(CustomerEntity entity);
}