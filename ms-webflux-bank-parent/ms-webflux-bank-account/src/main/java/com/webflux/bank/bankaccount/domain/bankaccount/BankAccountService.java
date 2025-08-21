package com.webflux.bank.bankaccount.domain.bankaccount;


import com.webflux.bank.bankaccount.domain.bankaccount.dto.BankAccountDto;
import com.webflux.bank.bankaccount.domain.bankaccount.dto.CreateBankAccountDto;
import com.webflux.bank.bankaccount.domain.bankaccount.dto.UpdateBankAccountDto;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface BankAccountService {
    Mono<BankAccountDto> create(CreateBankAccountDto dto);
    Flux<BankAccountDto> findAll();
    Mono<BankAccountDto> findByTransactionUuid(String id);
    Mono<BankAccountDto> update(String id, UpdateBankAccountDto dto);
    Mono<Void> delete(String id);
}
