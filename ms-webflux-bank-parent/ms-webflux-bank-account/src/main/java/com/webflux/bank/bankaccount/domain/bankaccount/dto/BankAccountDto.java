package com.webflux.bank.bankaccount.domain.bankaccount.dto;


import com.webflux.bank.bankaccount.domain.bankaccount.BankAccountConstants;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record BankAccountDto(UUID transactionUuid, LocalDateTime createdAt, LocalDateTime updatedAt,
                             UUID customerUuid, BankAccountConstants.Banks bank, BigDecimal totalBalance,
                             String accountNumber,
                             BankAccountConstants.Status status) implements Serializable {
}