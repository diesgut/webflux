package com.webflux.bank.customer.domain.person.mapper;

import com.webflux.bank.customer.domain.person.PersonEntity;
import com.webflux.bank.customer.domain.person.dto.PersonDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE,
        componentModel = MappingConstants.ComponentModel.SPRING)
public interface PersonEntityMapper {
    @Mapping(target = "firstName", source = "first_name")
    @Mapping(target = "lastName", source = "last_name")
    @Mapping(target = "documentType", source = "document_type")
    @Mapping(target = "documentNumber", source = "document_number")
    @Mapping(target = "transactionUuid", source = "transactionUuid")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "updatedAt", source = "updatedAt")
    PersonDto toDto(PersonEntity entity);

    @Mapping(target = "firstName", source = "first_name")
    @Mapping(target = "lastName", source = "last_name")
    @Mapping(target = "documentType", source = "document_type")
    @Mapping(target = "documentNumber", source = "document_number")
    @Mapping(target = "transactionUuid", source = "transactionUuid")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "updatedAt", source = "updatedAt")
    List<PersonDto> toDtoList(List<PersonEntity> entities);
}