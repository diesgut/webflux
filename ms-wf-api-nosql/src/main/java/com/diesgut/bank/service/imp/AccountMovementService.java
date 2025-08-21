package com.diesgut.bank.service.imp;

import com.diesgut.bank.infrastructure.exception.CustomException;
import com.diesgut.bank.model.AccountMovement;
import com.diesgut.bank.model.Customer;
import com.diesgut.bank.model.dto.PageSupport;
import com.diesgut.bank.repositories.AccountMovementRepository;
import com.diesgut.bank.service.IAccountMovementService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Duration;

@Slf4j
@Service
public class AccountMovementService implements IAccountMovementService {
    private final String REDIS_PREFIX = "movement::";
    private final AccountMovementRepository accountMovementRepository;
    private final ReactiveRedisTemplate<String, Long> redisTemplate;

    @Autowired
    private ReactiveMongoTemplate reactiveMongoTemplate;

    public AccountMovementService(AccountMovementRepository accountMovementRepository, ReactiveRedisTemplate<String, Long> redisTemplate) {
        this.accountMovementRepository = accountMovementRepository;
        this.redisTemplate = redisTemplate;
    }

    public Flux<AccountMovement> all() {
        return accountMovementRepository.findAll()
                .doFirst(() -> log.debug("Starting to get all account movements"))
                .map(accountMovement -> {
                    Customer customer = accountMovement.getCustomer();
                    customer.setFirstName(customer.getFirstName().toUpperCase());
                    customer.setLastName(customer.getLastName().toUpperCase());
                    return accountMovement;
                });
    }

    public Flux<AccountMovement> allError() {
        return accountMovementRepository.findAll()
                .flatMap(accountMovement -> {
                   if(accountMovement.getAccountMovementId().equals(1L)){
                       return Flux.error(new CustomException(HttpStatus.NOT_FOUND, "Error provocado"));
                    }
                    Customer customer = accountMovement.getCustomer();
                    customer.setFirstName(customer.getFirstName().toUpperCase());
                    customer.setLastName(customer.getLastName().toUpperCase());
                    return Flux.just(accountMovement);
                });
    }

    public Mono<AccountMovement> findById(String id) {
        return accountMovementRepository.findById(id);
    }

    public Mono<AccountMovement> save(AccountMovement accountMovement) {
        final String redisKey = REDIS_PREFIX + accountMovement.getAccountMovementId();

        Mono<Boolean> existsInRedis = redisTemplate.hasKey(redisKey);
        Mono<Boolean> existsInDB = accountMovementRepository.findByAccountMovementId(accountMovement.getAccountMovementId())
                .map(accountMovementInDB -> Boolean.TRUE)
                .defaultIfEmpty(Boolean.FALSE);
        return Mono.zip(existsInRedis, existsInDB)
                .flatMap(tuple2 -> {
                    boolean redisExists = Boolean.TRUE.equals(tuple2.getT1());
                    boolean dbExists = Boolean.TRUE.equals(tuple2.getT2());
                    if(redisExists || dbExists){
                        return Mono.error(new ResponseStatusException(HttpStatus.CONFLICT, "The movement already exists"));
                    }
                    return accountMovementRepository.save(accountMovement)
                            .doOnSuccess(dbSaved -> {
                                log.info("AccountMovement saved in MongoDB: {}", dbSaved);
                                redisTemplate.opsForValue()
                                        .set(redisKey, dbSaved.getAccountMovementId(), Duration.ofSeconds(3))
                                        .doOnSuccess(redisSaved -> log.info("AccountMovement saved in Redis: {}", redisSaved));
                            });
                });
    }

    public Mono<AccountMovement> save2(AccountMovement accountMovement) {
        return accountMovementRepository.save(accountMovement);
    }

    public Mono<Void> deleteById(String id) {
        return this.findById(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Account Movement not found")))
                .flatMap(accountMovement -> accountMovementRepository.deleteById(accountMovement.getId()));
    }

    public Mono<AccountMovement> updateTotalBalance(String id, BigDecimal totalBalance) {
        return this.findById(id)
                .flatMap(accountMovement -> {
                    accountMovement.setTotalBalance(totalBalance);
                    return accountMovementRepository.save(accountMovement);
                });
    }

    public Mono<PageSupport<AccountMovement>> findAllPageable(Pageable pageable){
        Query query = new Query();
        query.with(Sort.by("accountMovementId").ascending());
        query.skip(pageable.getPageNumber() * pageable.getPageSize());  // Desplazar el cursor
        query.limit(pageable.getPageSize());        // Limitar el número de elementos
        return reactiveMongoTemplate.find(query, AccountMovement.class)
                .collectList()
                .map(accountMovements -> {
                    return new PageSupport<>(accountMovements, pageable.getPageNumber(), pageable.getPageSize(), accountMovements.size());
                });
    }
}
