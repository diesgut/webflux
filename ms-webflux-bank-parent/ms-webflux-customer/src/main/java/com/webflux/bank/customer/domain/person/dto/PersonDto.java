package com.webflux.bank.customer.domain.person.dto;

import com.webflux.bank.customer.domain.person.PersonConstants;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

public record PersonDto(String transactionUuid, LocalDateTime createdAt, LocalDateTime updatedAt, String firstName,
                        String lastName, @NotNull PersonConstants.DocumentType documentType,
                        String documentNumber) implements Serializable {
}