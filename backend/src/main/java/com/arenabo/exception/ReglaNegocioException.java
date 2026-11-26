package com.arenabo.exception;

import org.springframework.http.HttpStatus;

/** Los datos son sintácticamente válidos pero incumplen una regla del negocio. */
public class ReglaNegocioException extends ApiException {

    public ReglaNegocioException(String mensaje) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, mensaje);
    }
}
