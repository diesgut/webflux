package com.webflux.bank.customer.domain.person;

import com.webflux.bank.customer.common.constants.ApiConstants;
import com.webflux.bank.customer.domain.person.dto.CreatePersonDto;
import com.webflux.bank.customer.domain.person.dto.PersonDto;
import com.webflux.bank.customer.domain.person.dto.UpdatePersonDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping(ApiConstants.API_V1_VERSION + "persons")
public class PersonController {

    private final PersonService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<PersonDto> create(@RequestBody CreatePersonDto dto) {
        log.info("Creating new person with data: {}", dto);
        return service.create(dto);
    }

    @GetMapping
    //@ResponseStatus(HttpStatus.CREATED) by default is 200 OK
    public Flux<PersonDto> getAll() {
        log.info("Fetching all customers");
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<PersonDto>> getById(@PathVariable("id") String id) {
        log.info("Fetching customer with ID: {}", id);
        return service.findByTransactionUuid(id)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public Mono<ResponseEntity<PersonDto>> update(@PathVariable("id") String id, @RequestBody UpdatePersonDto dto) {
        log.info("Updating person with transaction UUID: {} with data: {}", id, dto);
        return service.update(id, dto)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> delete(@PathVariable("id") String id) {
        log.info("Deleting person with transaction UUID: {}", id);
        return service.delete(id)
                .then(Mono.just(ResponseEntity.noContent().build()));
    }
}