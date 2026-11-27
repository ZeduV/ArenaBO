package com.arenabo.exception;

import java.time.Instant;
import java.util.Map;

public record ErrorRespuesta(int status, String error, String mensaje, Map<String, String> campos, Instant timestamp) {

    public static ErrorRespuesta de(int status, String error, String mensaje, Map<String, String> campos) {
        return new ErrorRespuesta(status, error, mensaje, campos, Instant.now());
    }
}

