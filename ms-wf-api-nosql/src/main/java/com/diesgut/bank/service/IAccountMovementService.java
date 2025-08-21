package com.diesgut.bank.service;

import com.diesgut.bank.model.AccountMovement;
import com.diesgut.bank.model.dto.PageSupport;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

public interface IAccountMovementService {
    Flux<AccountMovement> all();
    Flux<AccountMovement> allError();

    Mono<AccountMovement> findById(String id);
    Mono<Void> deleteById(String id);

    Mono<AccountMovement> save(AccountMovement accountMovement);
    Mono<AccountMovement> save2(AccountMovement accountMovement);

    Mono<AccountMovement> updateTotalBalance(String id, BigDecimal totalBalance);
    Mono<PageSupport<AccountMovement>> findAllPageable(Pageable pageable);
}
