package com.arenabo.exception;

import org.springframework.http.HttpStatus;

public class ConflictoException extends ApiException {

    public ConflictoException(String mensaje) {
        super(HttpStatus.CONFLICT, mensaje);
    }
}

