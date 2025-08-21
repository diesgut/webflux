package com.webflux.bank.customer.common.db;

import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

@NoRepositoryBean
public interface BaseRepository <T extends BaseEntity, ID> extends ReactiveCrudRepository<T, ID> {
    Mono<T> findByTransactionUuid(String uuid);
}
