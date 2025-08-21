package com.webflux.bank.customer.domain.customer.dto;

import com.webflux.bank.customer.domain.customer.CustomerConstants;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

public record UpdateCustomerDto(@NotNull CustomerPersonDto person, @NotNull String company, @NotNull String email, @NotNull String phoneNumber,
                                @NotNull com.webflux.bank.customer.domain.customer.CustomerConstants.Status status) implements Serializable {
}