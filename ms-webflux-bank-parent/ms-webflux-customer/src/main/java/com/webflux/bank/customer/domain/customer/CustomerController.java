package com.webflux.bank.customer.domain.customer;

import com.webflux.bank.customer.common.constants.ApiConstants;
import com.webflux.bank.customer.domain.customer.dto.CreateCustomerDto;
import com.webflux.bank.customer.domain.customer.dto.CustomerDto;
import com.webflux.bank.customer.domain.customer.dto.UpdateCustomerDto;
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
@RequestMapping(ApiConstants.API_V1_VERSION + "customers")
public class CustomerController {

    private final CustomerService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) // A more declarative way to set the success status
    public Mono<CustomerDto> create(@RequestBody CreateCustomerDto dto) {
        log.info("Creating new customer with details: {}", dto);
        // The service returns a Mono<CustomerDto>, which we return directly.
        // WebFlux handles the subscription and response serialization.
        return service.create(dto);
    }

    /*
    *  Spring WebFlux asume automáticamente lo siguiente:
    *   - Código de Estado HTTP Exitoso: Si el Flux emite cero o más elementos y se completa exitosamente, WebFlux enviará una respuesta con el código 200 OK.
    * - Manejo de Errores: Si el Flux emite un error, WebFlux convertirá ese error en una respuesta HTTP adecuada (por ejemplo, 500 Internal Server Error).
    * - Cabecera Content-Type: Spring inspecciona el tipo de dato del Flux (en este caso, CustomerDto) y establece automáticamente la cabecera Content-Type a application/json (o application/stream+json si el cliente lo solicita).
    *
    * ¿Cuándo SÍ deberías usar ResponseEntity?
    * - Establecer un Código de Estado Específico: Si quieres devolver un código de éxito que no sea 200 OK
    * - Añadir Cabeceras (Headers) Personalizadas: Si necesitas agregar cabeceras como ETag, Cache-Control o cabeceras personalizadas (X-Total-Count, etc.).
    * - Si el Flux está vacío, podrías querer devolver 204 No Content en lugar de un 200 OK con un array vacío [].
    * */
    @GetMapping
    public Flux<CustomerDto> getAll() {
        log.info("Fetching all customers");
        // The service returns a Flux<CustomerDto>. We return it directly.
        // WebFlux will stream the results as a JSON array to the client.
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<CustomerDto>> getById(@PathVariable("id") String id) {
        log.info("Fetching customer with ID: {}", id);
        // We compose the reactive chain:
        // 1. service.findByTransactionUuid(id) returns a Mono<CustomerDto>.
        // 2. .map() transforms the CustomerDto into a ResponseEntity.ok(dto).
        // 3. .defaultIfEmpty() provides a fallback ResponseEntity if the Mono is empty (not found).
        return service.findByTransactionUuid(id)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public Mono<ResponseEntity<CustomerDto>> update(@PathVariable("id") String id, @RequestBody UpdateCustomerDto dto) {
        log.info("Updating customer with ID: {} with details: {}", id, dto);
        // Similar to getById, we map the successful result to a ResponseEntity.
        return service.update(id, dto)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> delete(@PathVariable("id") String id) {
        log.info("Deleting customer with ID: {}", id);
        // service.delete(id) returns a Mono<Void> that completes upon deletion.
        // We chain this with .then() to return a successful response only after the deletion is complete.
        // .then() ignores the element from the source and proceeds with a new Mono.
        return service.delete(id)
                .then(Mono.just(ResponseEntity.noContent().build()));
    }
}
