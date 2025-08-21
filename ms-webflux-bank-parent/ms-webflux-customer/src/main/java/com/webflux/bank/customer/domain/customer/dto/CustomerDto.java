package com.webflux.bank.customer.domain.customer.dto;

import com.webflux.bank.customer.domain.customer.CustomerConstants;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@AllArgsConstructor
@Data
public class CustomerDto {
    @NotNull private String transactionUuid;
    @NotNull private LocalDateTime createdAt;
    @NotNull private LocalDateTime updatedAt;
    @NotNull private CustomerPersonDto person;
    @NotNull private String company;
    @NotNull private String email;
    @NotNull private String phoneNumber;
    @NotNull private CustomerConstants.Status status;
}