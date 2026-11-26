package com.arenabo.exception;

import java.time.Instant;
import java.util.Map;

/** Formato único de error devuelto por toda la API. */
public record ErrorRespuesta(int status, String error, String mensaje, Map<String, String> campos, Instant timestamp) {

    public static ErrorRespuesta de(int status, String error, String mensaje, Map<String, String> campos) {
        return new ErrorRespuesta(status, error, mensaje, campos, Instant.now());
    }
}
