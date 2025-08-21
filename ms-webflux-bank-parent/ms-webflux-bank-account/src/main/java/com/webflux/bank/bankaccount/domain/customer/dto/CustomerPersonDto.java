package com.webflux.bank.bankaccount.domain.customer.dto;

import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.util.UUID;

public record CustomerPersonDto(@NotNull UUID transactionUuid) implements Serializable {
}