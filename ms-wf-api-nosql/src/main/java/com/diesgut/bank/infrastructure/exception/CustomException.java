package com.diesgut.bank.infrastructure.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class CustomException extends RuntimeException {
    private HttpStatus statusCode;
    public CustomException(String message) {
        super(message);
    }
    public CustomException(HttpStatus statusCode, String mensaje) {
        super(mensaje);
        this.statusCode = statusCode;
    }
}
