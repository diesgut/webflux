package com.webflux.bank.bankaccount.common.exception.handler;

import com.webflux.bank.bankaccount.common.exception.BusinessException;
import com.webflux.bank.bankaccount.common.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {

    /**
     * Manejador de último recurso para cualquier excepción no controlada.
     * Devuelve un Mono<ResponseEntity> para mantenerse en el paradigma no bloqueante.
     */
    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<ApiExceptionResponse>> handleGenericException(Exception ex) {
        log.error("Unhandled exception occurred", ex); // Siempre loguea los errores inesperados

        ApiExceptionResponse response = ApiExceptionResponse.builder()
                .type("TECHNICAL_ERROR")
                .title("An unexpected error occurred")
                .code("ERR-500-GENERIC")
                .detail("The server encountered an unexpected condition.") // Mensaje genérico para no filtrar detalles
                .build();

        // Se envuelve la respuesta en un Mono para ser reactivo.
        return Mono.just(ResponseEntity.internalServerError().body(response));
    }

    /**
     * Manejador para excepciones de negocio controladas.
     * Utiliza el HttpStatus definido dentro de la propia BusinessException.
     */
    @ExceptionHandler(BusinessException.class)
    public Mono<ResponseEntity<ApiExceptionResponse>> handleBusinessException(BusinessException ex) {
        log.warn("BusinessException caught: code={}, message={}", ex.getCode(), ex.getMessage());

        ApiExceptionResponse response = ApiExceptionResponse.builder()
                .type("BUSINESS_ERROR")
                .title("A business rule was violated")
                .code(ex.getCode())
                .detail(ex.getMessage()) // El mensaje de la excepción de negocio es seguro para mostrarlo.
                .build();

        // ¡CORREGIDO! Se usa el status de la excepción y se envuelve en un Mono.
        return Mono.just(ResponseEntity.status(ex.getStatus()).body(response));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public Mono<ResponseEntity<ApiExceptionResponse>> handleResourceNotFoundException(ResourceNotFoundException ex) {
        log.warn("ResourceNotFoundException caught: code={}, message={}", "resource", ex.getMessage());

        ApiExceptionResponse response = ApiExceptionResponse.builder()
                .type("RESOURCE_NOT_FOUND_ERROR")
                .title("A business rule was violated")
                .code("resource")
                .detail(ex.getMessage()) // El mensaje de la excepción de negocio es seguro para mostrarlo.
                .build();
        return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).body(response));
    }

    @ExceptionHandler(WebClientResponseException.class)
    public Mono<ResponseEntity<ApiExceptionResponse>> handleWebClientResponseException(WebClientResponseException ex) {
        String message = ex.getMessage();
        if (ex instanceof WebClientResponseException.NotFound notFoundException) {
            message = notFoundException.getMessage();
        }

        log.warn("WebClientResponseException caught: code={}, message={}", ex.getStatusCode(), ex.getMessage());
        ApiExceptionResponse response = ApiExceptionResponse.builder()
                .type("RESOURCE_NOT_FOUND_ERROR")
                .title("A business rule was violated")
                .code("resource")
                .detail(message) // El mensaje de la excepción de negocio es seguro para mostrarlo.
                .build();
        return Mono.just(ResponseEntity.status(ex.getStatusCode()).body(response));
    }
}
