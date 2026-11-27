package com.arenabo.reserva.dto;

import com.arenabo.reserva.ReservaService.SolicitudManual;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record ReservaManualRequest(@NotNull Long canchaId, @NotNull LocalDateTime inicio,
                                   @Min(1) @Max(12) int horas,
                                   @NotBlank @Size(max = 120) String contactoNombre,
                                   @Size(max = 30) @Pattern(regexp = "^[0-9+\\- ]*$", message = "Teléfono inválido")
                                   String contactoTelefono) {

    public SolicitudManual aSolicitud() {
        return new SolicitudManual(canchaId, inicio, horas, contactoNombre, contactoTelefono);
    }
}

