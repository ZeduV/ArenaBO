package com.arenabo.reserva.dto;

import com.arenabo.reserva.BloqueoCancha;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record BloqueoDto(Long id, Long canchaId, LocalDateTime inicio, LocalDateTime fin, String motivo) {

    public record Request(@NotNull LocalDateTime inicio, @NotNull LocalDateTime fin, @Size(max = 200) String motivo) {
    }

    public static BloqueoDto de(BloqueoCancha b) {
        return new BloqueoDto(b.getId(), b.getCanchaId(), b.getInicio(), b.getFin(), b.getMotivo());
    }
}

