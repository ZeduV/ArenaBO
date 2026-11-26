package com.arenabo.exception;

import org.springframework.http.HttpStatus;

/**
 * Base de los errores de negocio. Cada subclase fija su código HTTP, de modo que
 * GlobalExceptionHandler trata a todas de forma polimórfica con un solo método.
 */
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;

    protected ApiException(HttpStatus status, String mensaje) {
        super(mensaje);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
