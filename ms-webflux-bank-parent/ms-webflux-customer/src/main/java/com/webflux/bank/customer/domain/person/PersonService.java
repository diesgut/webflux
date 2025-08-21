package com.webflux.bank.customer.domain.person;


import com.webflux.bank.customer.domain.person.dto.CreatePersonDto;
import com.webflux.bank.customer.domain.person.dto.PersonDto;
import com.webflux.bank.customer.domain.person.dto.UpdatePersonDto;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface PersonService {
    /**
     * Creates a new person asynchronously.
     * @return A Mono that emits the created PersonDto upon completion.
     */
    Mono<PersonDto> create(CreatePersonDto createPersonDto);

    /**
     * Fetches all people as an asynchronous stream.
     * @return A Flux that emits each PersonDto as it becomes available.
     */
    Flux<PersonDto> findAll();

    /**
     * Finds a single person by their UUID.
     * @return A Mono that emits the PersonDto if found, or completes empty if not found.
     */
    Mono<PersonDto> findByTransactionUuid(String id);

    /**
     * Updates an existing person asynchronously.
     * @return A Mono that emits the updated PersonDto, or completes empty if not found.
     */
    Mono<PersonDto> update(String id, UpdatePersonDto updatePersonDto);

    /**
     * Deletes a person asynchronously.
     * @return A Mono<Void> that signals completion when the deletion is done.
     */
    Mono<Void> delete(String id);
}
