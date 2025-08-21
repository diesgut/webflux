package com.diesgut.bank.infrastructure.config;

import com.diesgut.bank.infrastructure.exception.CustomException;
import com.diesgut.bank.infrastructure.exception.ExceptionResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CustomException.class)
    public Mono<ResponseEntity<ExceptionResponse>> hadlerCustomException(CustomException ex) {
        ExceptionResponse exceptionResponse = new ExceptionResponse();
        exceptionResponse.setDetalles(ex.getMessage());
        exceptionResponse.setMensaje(ex.getMessage());
        exceptionResponse.setTimestamp(LocalDateTime.now());
        exceptionResponse.setStatusCode(ex.getStatusCode());
        return Mono.just(new ResponseEntity<>(exceptionResponse, ex.getStatusCode()));
    }
}
