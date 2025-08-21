package com.diesgut.bank.repositories;

import com.diesgut.bank.model.AccountMovement;
import com.diesgut.bank.model.dto.PageSupport;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface AccountMovementRepository extends ReactiveMongoRepository<AccountMovement, String> {
    Mono<AccountMovement> findByAccountMovementId(Long accountMovementId);

    default Mono<PageSupport<AccountMovement>> findAllPageable(Pageable pageable){
        return this.findAll().skip(pageable.getPageNumber() * pageable.getPageSize())
                .limitRate(pageable.getPageSize())
                .collectList()
                .map(accountMovements -> {
                    return new PageSupport<>(accountMovements, pageable.getPageNumber(), pageable.getPageSize(), accountMovements.size());
                });
    }

}
