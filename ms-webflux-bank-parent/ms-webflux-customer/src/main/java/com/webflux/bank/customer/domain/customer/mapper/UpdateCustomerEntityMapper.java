package com.webflux.bank.customer.domain.customer.mapper;

import com.webflux.bank.customer.domain.customer.CustomerEntity;
import com.webflux.bank.customer.domain.customer.dto.UpdateCustomerDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface UpdateCustomerEntityMapper {
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(source = "person.id", target = "person_id")
    @Mapping(source = "company", target = "company")
    @Mapping(source = "phoneNumber", target = "phone_number")
    @Mapping(source = "status", target = "status")
    CustomerEntity partialUpdate(UpdateCustomerDto dto, @MappingTarget CustomerEntity personEntity); //update an existing personEntity object
}