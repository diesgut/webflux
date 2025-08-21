package com.diesgut.bank.controller;

import com.diesgut.bank.model.AccountMovement;
import static com.diesgut.bank.util.TestConstants.*;

import com.diesgut.bank.service.imp.AccountMovementService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.when;

import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
public class AccountMovementControllerTest {

    private WebTestClient webTestClient;

    @Mock
    private AccountMovementService accountMovementService;

    @InjectMocks
    private AccountMovementController accountMovementController;

    @BeforeEach
    void setUp() {
        webTestClient = WebTestClient.bindToController(accountMovementController).build();
    }


    @Test
    void testAllAccountMovements() {
        // Creamos un Flux con datos de prueba
        Flux<AccountMovement> accountMovementFlux = Flux.just(ACCOUNT_MOVEMENT_1, ACCOUNT_MOVEMENT_2);

        // Simulamos que accountMovementService.all() devuelve el Flux
        when(accountMovementService.all()).thenReturn(accountMovementFlux);

        // Realizamos la prueba con WebTestClient
        webTestClient.get()
                .uri("/account-movements") // Cambia a tu URL de API
                .exchange()
                .expectStatus().isOk() // Verifica que el estado HTTP sea 200 OK
                .expectHeader().contentType("application/json") // Verifica que la respuesta sea JSON
                .expectBodyList(AccountMovement.class) // Verifica que el cuerpo sea una lista de AccountMovement
                .hasSize(2) // Verifica que la lista tenga 2 elementos
                .contains(ACCOUNT_MOVEMENT_1, ACCOUNT_MOVEMENT_2); // Verifica que los movimientos estén en la respuesta
    }

    @Test
    void testGetById_Found() {
        // Simulamos que el servicio devuelve el AccountMovement cuando se busca por id
        when(accountMovementService.findById("67e1c4950c23460b22660600")).thenReturn(Mono.just(ACCOUNT_MOVEMENT_1));

        // Realizamos la prueba con WebTestClient
        webTestClient.get()
                .uri("/account-movements/67e1c4950c23460b22660600")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType("application/json")
                .expectBody(AccountMovement.class)
                .isEqualTo(ACCOUNT_MOVEMENT_1);
    }

    @Test
    void testGetById_NotFound() {
        // Simulamos que no se encuentra el AccountMovement cuando se busca por id
        when(accountMovementService.findById("12345")).thenReturn(Mono.empty());

        // Realizamos la prueba con WebTestClient
        webTestClient.get()
                .uri("/account-movements/12345")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody().isEmpty();
    }

    @Test
    void testSave_Success() {
        AccountMovement accountMovement = ACCOUNT_MOVEMENT_1;
        when(accountMovementService.save(accountMovement)).thenReturn(Mono.just(accountMovement));

        webTestClient.post()
                .uri("/account-movements")
                .bodyValue(accountMovement)
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().contentType("application/json")
                .expectBody()
                .jsonPath("$.message").isEqualTo("AccountMovement created successfully")
                .jsonPath("$.status").isEqualTo(201);
    }

    @Test
    void testSave_BadRequest_ValidationError() {
        AccountMovement accountMovement = new AccountMovement(); // Faltan campos obligatorios
        webTestClient.post()
                .uri("/account-movements")
                .bodyValue(accountMovement)
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType("application/json")
                .expectBody()
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.errors[0]").exists();
    }

    @Test
    void testSave_InternalServerError() {
        AccountMovement accountMovement = ACCOUNT_MOVEMENT_1;
        when(accountMovementService.save(accountMovement)).thenReturn(Mono.error(new ResponseStatusException(HttpStatus.CONFLICT, "The movement already exists")));

        // Realizamos la prueba con WebTestClient
        webTestClient.post()
                .uri("/account-movements")
                .bodyValue(accountMovement)
                .exchange()
                .expectStatus().is4xxClientError()
                .expectHeader().contentType("application/json")
                .expectBody()
                .jsonPath("$.status").isEqualTo(409)
                .jsonPath("$.error").isEqualTo("The movement already exists");
    }

    @Test
    void testDelete_SuccessAndNotFound() {
        String validId = "1234";
        String invalidId = "5678";

        when(accountMovementService.deleteById(validId)).thenReturn(Mono.empty());
        when(accountMovementService.deleteById(invalidId))
                .thenReturn(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Account Movement not found")));

        webTestClient.delete()
                .uri("/account-movements/{id}", validId)
                .exchange()
                .expectStatus().isNoContent()
                .expectBody().isEmpty();

        webTestClient.delete()
                .uri("/account-movements/{id}", invalidId)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody().isEmpty();
    }

    @Test
    void testUpdate_Success() {
        String validId = "12345";
        BigDecimal newTotalBalance = BigDecimal.valueOf(2000);
        AccountMovement accountMovement = ACCOUNT_MOVEMENT_1.clone();
        accountMovement.setTotalBalance(newTotalBalance);

        when(accountMovementService.updateTotalBalance(validId, newTotalBalance))
                .thenReturn(Mono.just(accountMovement));

        webTestClient.put()
                .uri(uriBuilder -> uriBuilder.path("/account-movements/{id}").queryParam("totalBalance", newTotalBalance) .build(validId))
                .exchange()
                .expectStatus().isOk()
                .expectBody(Map.class)
                .consumeWith(response -> {
                    Object accountMovementObj = Objects.requireNonNull(response.getResponseBody()).get("accountMovement");
                    AccountMovement accountMovementResponse = new ObjectMapper().convertValue(accountMovementObj, AccountMovement.class);
                    Assertions.assertEquals(accountMovementResponse, accountMovement);
                });
    }

    @Test
    void testUpdate_NotFound() {
        String invalidId = "67890";
        BigDecimal newTotalBalance = BigDecimal.valueOf(2000);

        when(accountMovementService.updateTotalBalance(invalidId, newTotalBalance))
                .thenReturn(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Account Movement not found")));

        webTestClient.put()
                .uri(uriBuilder -> uriBuilder.path("/account-movements/{id}").queryParam("totalBalance", newTotalBalance) .build(invalidId))
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.error").isEqualTo("Account Movement not found");
    }
}
