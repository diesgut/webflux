package com.webflux.bank.customer.domain.person.dto;

import com.webflux.bank.customer.domain.person.PersonConstants;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

public record CreatePersonDto(@NotNull String firstName, @NotNull String lastName,
                              @NotNull PersonConstants.DocumentType documentType,
                              @NotNull String documentNumber) implements Serializable {
}