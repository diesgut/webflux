package com.diesgut.bank.service;

import com.diesgut.bank.model.AccountMovement;
import com.diesgut.bank.repositories.AccountMovementRepository;
import com.diesgut.bank.service.imp.AccountMovementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static  org.junit.jupiter.api.Assertions.*;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.ReactiveValueOperations;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;

import static com.diesgut.bank.util.TestConstants.ACCOUNT_MOVEMENT_1;
import static com.diesgut.bank.util.TestConstants.ACCOUNT_MOVEMENT_2;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AccountMovementServiceTest {
    @Mock
    private AccountMovementRepository accountMovementRepository;

    @Mock
    private ReactiveRedisTemplate<String, Long> redisTemplate;

    @Mock
    private ReactiveValueOperations<String, Long> opsForValue;

    @InjectMocks
    private AccountMovementService accountMovementService;

    @BeforeEach
    void setUp() {
        lenient().when(redisTemplate.opsForValue()).thenReturn(opsForValue);
    }


    @Test
    void testAll() {
        Flux<AccountMovement> accountMovementFlux = Flux.just(ACCOUNT_MOVEMENT_1, ACCOUNT_MOVEMENT_2);

        when(accountMovementRepository.findAll()).thenReturn(accountMovementFlux);

        Flux<AccountMovement> result = accountMovementService.all();

        assertEquals(2, result.collectList().block().size());
        assertEquals(1L, result.collectList().block().get(0).getAccountMovementId());
        assertEquals(2L, result.collectList().block().get(1).getAccountMovementId());
        assertEquals("Gerardo".toUpperCase(), result.collectList().block().get(0).getCustomer().getFirstName());
        assertEquals("Kymberly".toUpperCase(), result.collectList().block().get(1).getCustomer().getFirstName());
    }

    @Test
    void testFindById() {
        AccountMovement accountMovement = ACCOUNT_MOVEMENT_2.clone();

        when(accountMovementRepository.findById(accountMovement.getId()))
                .thenReturn(Mono.just(accountMovement));

        Mono<AccountMovement> result = accountMovementService.findById(accountMovement.getId());

        assertEquals(accountMovement, result.block());
    }

    @Test
    void testSaveWhenMovementExistsInRedisOrDB() {
        AccountMovement accountMovement = ACCOUNT_MOVEMENT_1.clone();
        final String REDIS_KEY = "movement::" + accountMovement.getAccountMovementId();

        when(redisTemplate.hasKey(REDIS_KEY)).thenReturn(Mono.just(true));
        when(accountMovementRepository.findByAccountMovementId(accountMovement.getAccountMovementId()))
                .thenReturn(Mono.empty());

        StepVerifier.create(accountMovementService.save(accountMovement))
                .expectErrorMatches(throwable -> throwable instanceof ResponseStatusException &&
                        ((ResponseStatusException) throwable).getStatusCode() == HttpStatus.CONFLICT)
                .verify();
    }

    @Test
    void testSaveWhenMovementExistsInDB() {
        AccountMovement accountMovement = ACCOUNT_MOVEMENT_1.clone();
        final String REDIS_KEY = "movement::" + accountMovement.getAccountMovementId();

        when(redisTemplate.hasKey(REDIS_KEY)).thenReturn(Mono.just(false));
        when(accountMovementRepository.findByAccountMovementId(accountMovement.getAccountMovementId()))
                .thenReturn(Mono.just(accountMovement));

        StepVerifier.create(accountMovementService.save(accountMovement))
                .expectErrorMatches(throwable -> throwable instanceof ResponseStatusException &&
                        ((ResponseStatusException) throwable).getStatusCode() == HttpStatus.CONFLICT)
                .verify();
    }

    @Test
    void testSaveWhenMovementDoesNotExistInRedisOrDB() {
        AccountMovement accountMovement = ACCOUNT_MOVEMENT_1.clone();
        final String REDIS_KEY = "movement::" + accountMovement.getAccountMovementId();

        when(redisTemplate.hasKey(REDIS_KEY)).thenReturn(Mono.just(false));
        when(accountMovementRepository.findByAccountMovementId(accountMovement.getAccountMovementId()))
                .thenReturn(Mono.empty());
        when(opsForValue.set(REDIS_KEY, accountMovement.getAccountMovementId(), Duration.ofSeconds(3))).thenReturn(Mono.just(true));
        when(accountMovementRepository.save(accountMovement))
                .thenReturn(Mono.just(accountMovement));

        StepVerifier.create(accountMovementService.save(accountMovement))
                .expectNext(accountMovement)
                .verifyComplete();


        verify(opsForValue, times(1)).set(REDIS_KEY, accountMovement.getAccountMovementId(), Duration.ofSeconds(3));
        verify(accountMovementRepository, times(1)).save(accountMovement);
    }


    void testDeleteByIdWhenNotFound() {
        AccountMovement accountMovement = ACCOUNT_MOVEMENT_1.clone();

        when(accountMovementRepository.findById(accountMovement.getId())).thenReturn(Mono.empty());

        StepVerifier.create(accountMovementService.deleteById(accountMovement.getId()))
                .expectErrorMatches(throwable -> throwable instanceof ResponseStatusException &&
                        ((ResponseStatusException) throwable).getStatusCode() == HttpStatus.NOT_FOUND)
                .verify();
    }

    @Test
    void testDeleteByIdWhenFound() {
        AccountMovement accountMovement = ACCOUNT_MOVEMENT_1;

        when(accountMovementRepository.findById(accountMovement.getId())).thenReturn(Mono.just(accountMovement));
        when(accountMovementRepository.deleteById(accountMovement.getId())).thenReturn(Mono.empty());

        StepVerifier.create(accountMovementService.deleteById(accountMovement.getId()))
                .verifyComplete();

        verify(accountMovementRepository, times(1)).deleteById(accountMovement.getId());
    }
}

