package com.webflux.bank.bankaccount.domain.bankaccount.dto;

import com.webflux.bank.bankaccount.domain.bankaccount.BankAccountConstants;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;

public record CreateBankAccountDto(String customerUuid, BankAccountConstants.Banks bank,
                                   String accountNumber,
                                   BigDecimal totalBalance,
                                   BankAccountConstants.Status status) implements Serializable {
}