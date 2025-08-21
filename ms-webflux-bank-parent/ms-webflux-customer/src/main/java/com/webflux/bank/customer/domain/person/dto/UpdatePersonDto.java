package com.webflux.bank.customer.domain.person.dto;

import com.webflux.bank.customer.domain.person.PersonConstants;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

public record UpdatePersonDto(String firstName, String lastName, @NotNull PersonConstants.DocumentType documentType,
                              String documentNumber) implements Serializable {
}