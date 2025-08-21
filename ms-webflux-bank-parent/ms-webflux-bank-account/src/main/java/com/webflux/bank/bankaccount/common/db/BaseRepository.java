package com.webflux.bank.bankaccount.common.db;

import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

@NoRepositoryBean
public interface BaseRepository <T extends BaseEntity, ID> extends ReactiveCrudRepository<T, ID> {
    Mono<T> findByTransactionUuid(String uuid);
    Mono<Boolean> existsByCreatedAt(String uuid);
}
