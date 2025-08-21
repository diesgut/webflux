package com.diesgut.bank.controller;

import com.diesgut.bank.model.AccountMovement;
import com.diesgut.bank.model.OperationType;
import com.diesgut.bank.model.dto.PageSupport;
import com.diesgut.bank.service.IAccountMovementService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.reactive.WebFluxLinkBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@CrossOrigin("*")
@RestController
@RequestMapping("/account-movements")
public class AccountMovementController {
    private final IAccountMovementService accountMovementService;

    public AccountMovementController(IAccountMovementService accountMovementService) {
        this.accountMovementService = accountMovementService;
    }

    @GetMapping()
    public Mono<ResponseEntity<Flux<AccountMovement>>> all() {
        return Mono.just(
                ResponseEntity.ok(
                        accountMovementService.all()
                                .delayElements(Duration.ofMillis(10)) // Aplicar un retraso a cada elemento en el Flux
                )
        );
    }


    @GetMapping(value = "/pageable")
    public Mono<ResponseEntity<PageSupport<AccountMovement>>> allPageable(@RequestParam(name = "page", defaultValue = "0") int page, @RequestParam(name = "size", defaultValue = "10") int size) {
        Pageable pageRequest = PageRequest.of(page, size);
        return accountMovementService.findAllPageable(pageRequest)
                .map(p -> ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(p)
                )
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @GetMapping(value = "/error")
    public Mono<ResponseEntity<Flux<AccountMovement>>> globalError() {
        return Mono.just(
                ResponseEntity.ok(
                        accountMovementService.allError()
                                .delayElements(Duration.ofMillis(10)) // Aplicar un retraso a cada elemento en el Flux
                )
        );
    }

    @GetMapping(value = "/{id}")
    public Mono<ResponseEntity<AccountMovement>> getById(@PathVariable String id) {
        return accountMovementService.findById(id)
                .map(movement -> new ResponseEntity<>(movement, HttpStatus.OK))
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @GetMapping(value = "/hateoas/{id}")
    public Mono<EntityModel<AccountMovement>> getByIdHateoas(@PathVariable String id) {
        Mono<Link> linkSelf = WebFluxLinkBuilder.linkTo(WebFluxLinkBuilder.methodOn(AccountMovementController.class).getById(id))
                .withSelfRel().toMono();
        return accountMovementService.findById(id)
                .zipWith(linkSelf, (accountMovement, link) -> EntityModel.of(accountMovement, link));
        //zipWith genera un flujo y lo concatena con otro flujo, y brinda variables que representan a cada flujo
    }


    @PostMapping()
    public Mono<ResponseEntity<Map<String, Object>>> save(@Valid @RequestBody Mono<AccountMovement> accountMovement, UriComponentsBuilder uriBuilder) {
        Map<String, Object> response = new HashMap<>();
        return accountMovement.flatMap(accountMovementService::save)
                .map(accountMovementSaved -> {
                URI location = uriBuilder.path("/account-movements/{id}")
                            .buildAndExpand(accountMovementSaved.getId())
                            .toUri();

                    response.put("accountMovement", accountMovementSaved);
                    response.put("message", "AccountMovement created successfully");
                    response.put("status", HttpStatus.CREATED.value());
                    return ResponseEntity.created(location).body(response);
                })
                .onErrorResume(error -> {
                    if (error instanceof WebExchangeBindException e) {
                        return Flux.fromIterable(e.getFieldErrors())
                                .map(fieldError -> "The field " + fieldError.getField() + " " + fieldError.getDefaultMessage())
                                .collectList()
                                .flatMap(errors -> {
                                    response.put("errors", errors);
                                    response.put("status", HttpStatus.BAD_REQUEST.value());
                                    return Mono.just(new ResponseEntity<>(response, HttpStatus.BAD_REQUEST));
                                });
                    }
                    if (error instanceof ResponseStatusException ex) {
                        response.put("error", ex.getReason());
                        response.put("status", ex.getStatusCode().value());
                        return Mono.just(new ResponseEntity<>(response, ex.getStatusCode()));
                    }

                    response.put("error", "Unexpected error occurred");
                    response.put("details", error.getMessage());
                    response.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
                    return Mono.just(new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR));
                });
    }

    @DeleteMapping(value="/{id}")
    public Mono<ResponseEntity<Void>> deleteById(@PathVariable String id) {
        return accountMovementService.deleteById(id)//Mono<AccountMovement>
              //  .map(p->new ResponseEntity<>(p, HttpStatus.NO_CONTENT))//no se ejecuta, emision anterior es vacio
              //  .then(Mono.just(new ResponseEntity<Void>(HttpStatus.NO_CONTENT))) //ignora emision anterior y ejecuta otro mono o flux
                .thenReturn(new ResponseEntity<Void>(HttpStatus.NO_CONTENT))
                .onErrorResume(error -> {
                    return Mono.just(error).cast(ResponseStatusException.class)
                            .map(e -> new ResponseEntity<Void>(e.getStatusCode()));
                });
    }

    @PutMapping(value = "/{id}")
    public Mono<ResponseEntity<Map<String, Object>>> update(@PathVariable String id, @RequestParam("totalBalance") BigDecimal totalBalance) {
        Map<String, Object> response = new HashMap<>();
        return accountMovementService.updateTotalBalance(id, totalBalance)//Mono<Producto>
                .map(accountMovement -> {
                    response.put("accountMovement", accountMovement);
                    response.put("message", "AccountMovement updated successfully");
                    response.put("status", HttpStatus.OK.value());
                    return new ResponseEntity<>(response, HttpStatus.OK);
                })//Mono<ResponseEntity<Producto>>
                .onErrorResume(error -> {
                    if (error instanceof ResponseStatusException ex) {
                        response.put("error", ex.getReason());
                        response.put("status", ex.getStatusCode().value());
                        return Mono.just(new ResponseEntity<>(response, ex.getStatusCode()));
                    }

                    response.put("error", "Unexpected error occurred");
                    response.put("details", error.getMessage());
                    response.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
                    return Mono.just(new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR));
                });
    }

    @GetMapping(value = "/operation-types")
    public Mono<ResponseEntity<Flux<OperationType>>> allOperationTypes() {
        Flux<OperationType> flxOperationTypes = Flux.just(OperationType.RETIRO_OPERATION_TYPE, OperationType.CTS_DEPOSIT_OPERATION_TYPE, OperationType.SALARY_DEPOSIT_OPERATION_TYPE);
        return Mono.just(
                ResponseEntity.ok(
                        flxOperationTypes.delayElements(Duration.ofMillis(100))
                )
        );
    }

    
}

