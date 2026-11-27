package com.arenabo.cancha.dto;

import com.arenabo.cancha.CanchaService.DatosCanchaSolicitud;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

public record CanchaRequest(
        @NotBlank @Size(max = 120) String nombre,
        @NotNull Long deporteId,
        @NotNull @DecimalMin(value = "0.01", message = "El precio debe ser mayor que cero")
        @DecimalMax("100000") BigDecimal precioHora,
        @Size(max = 2000) String descripcion,
        @Size(max = 10) List<@NotBlank @Size(max = 500) String> fotos) {

    public DatosCanchaSolicitud aSolicitud() {
        return new DatosCanchaSolicitud(nombre, deporteId, precioHora, descripcion, fotos);
    }
}

