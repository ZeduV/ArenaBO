package com.arenabo.exception;

import org.springframework.http.HttpStatus;

/** El recurso existe pero el estado actual impide la operación (p. ej. horario ocupado). */
public class ConflictoException extends ApiException {

    public ConflictoException(String mensaje) {
        super(HttpStatus.CONFLICT, mensaje);
    }
}
