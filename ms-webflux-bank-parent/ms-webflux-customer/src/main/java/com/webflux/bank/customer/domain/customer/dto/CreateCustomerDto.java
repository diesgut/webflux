package com.webflux.bank.customer.domain.customer.dto;

import com.webflux.bank.customer.domain.customer.CustomerConstants;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class CreateCustomerDto {
    private CustomerPersonDto person;
    @NotNull String company;
    @NotNull String email;
    @NotNull String phoneNumber;
    @NotNull CustomerConstants.Status status;
}