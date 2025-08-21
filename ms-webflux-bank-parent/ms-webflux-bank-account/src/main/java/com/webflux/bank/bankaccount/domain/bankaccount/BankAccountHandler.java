package com.webflux.bank.bankaccount.domain.bankaccount;

import com.webflux.bank.bankaccount.domain.bankaccount.dto.BankAccountDto;
import com.webflux.bank.bankaccount.domain.bankaccount.dto.CreateBankAccountDto;
import com.webflux.bank.bankaccount.domain.bankaccount.dto.UpdateBankAccountDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.net.URI;

@Slf4j
@Component // Lo marcamos como un componente de Spring para que pueda ser inyectado
@RequiredArgsConstructor
public class BankAccountHandler {

    private static final String ID = "id";
    private final BankAccountService service;

    /**
     * Maneja la creación de una nueva cuenta bancaria.
     * Equivalente a tu método create().
     */
    public Mono<ServerResponse> create(ServerRequest request) {
        Mono<CreateBankAccountDto> dtoMono = request.bodyToMono(CreateBankAccountDto.class);

        return dtoMono.flatMap(dto -> {
            log.info("Handler: Creating new bank account with data: {}", dto);
            return service.create(dto);
        }).flatMap(createdDto ->
                ServerResponse
                        .created(URI.create(request.uri().toString() + "/" + createdDto.transactionUuid()))
                        .bodyValue(createdDto)
        );
    }

    /**
     * Maneja la obtención de todas las cuentas bancarias.
     * Equivalente a tu método getAll().
     */
    public Mono<ServerResponse> getAll(ServerRequest request) {
        log.info("Handler: Fetching all bank accounts");
        return ServerResponse.ok().body(service.findAll(), BankAccountDto.class);
    }

    /**
     * Maneja la obtención de una cuenta por su UUID.
     * Equivalente a tu método getById().
     */
    public Mono<ServerResponse> getById(ServerRequest request) {
        String id = request.pathVariable(ID);
        log.info("Handler: Fetching bank account with ID: {}", id);

        return service.findByTransactionUuid(id)
                .flatMap(dto -> ServerResponse.ok().bodyValue(dto))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    /**
     * Maneja la actualización de una cuenta bancaria.
     * Equivalente a tu método update().
     */
    public Mono<ServerResponse> update(ServerRequest request) {
        String id = request.pathVariable(ID);
        Mono<UpdateBankAccountDto> dtoMono = request.bodyToMono(UpdateBankAccountDto.class);

        return dtoMono.flatMap(dto -> {
                    log.info("Handler: Updating bank account with ID: {} with data: {}", id, dto);
                    return service.update(id, dto);
                })
                .flatMap(updatedDto -> ServerResponse.ok().bodyValue(updatedDto))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    /**
     * Maneja la eliminación de una cuenta bancaria.
     * Equivalente a tu método delete().
     */
    public Mono<ServerResponse> delete(ServerRequest request) {
        String id = request.pathVariable(ID);
        log.info("Handler: Deleting bank account with ID: {}", id);

        // La lógica aquí es un poco diferente. Queremos asegurarnos de que el borrado
        // se complete antes de responder.
        // service.delete(id) devuelve Mono<Void>, lo que indica que no emite ningún item al completarse.
        // Lo encadenamos con .then() para ejecutar una acción *después* de que se complete.
        return service.delete(id)
                .then(ServerResponse.noContent().build());
    }
}