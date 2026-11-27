package com.arenabo.reserva.dto;

import com.arenabo.reserva.ReservaService.SolicitudReserva;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record CrearReservaRequest(@NotNull Long canchaId, @NotNull LocalDateTime inicio,
                                  @Min(1) @Max(12) int horas) {

    public SolicitudReserva aSolicitud() {
        return new SolicitudReserva(canchaId, inicio, horas);
    }
}

