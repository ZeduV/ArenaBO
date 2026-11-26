package com.arenabo.complejo.dto;

import com.arenabo.complejo.DatosComplejo;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

/** Cuerpo para editar (administrador) o crear (superadmin; administradorId opcional) un complejo. */
public record ComplejoRequest(
        @NotBlank @Size(max = 120) String nombre,
        @Size(max = 2000) String descripcion,
        @NotBlank @Size(max = 200) String direccion,
        @NotBlank @Size(max = 80) String ciudad,
        @DecimalMin("-90") @DecimalMax("90") Double latitud,
        @DecimalMin("-180") @DecimalMax("180") Double longitud,
        @NotNull LocalTime horaApertura,
        @NotNull LocalTime horaCierre,
        @Size(max = 10) List<@NotBlank @Size(max = 500) String> fotos,
        UUID administradorId) {

    public DatosComplejo aDatos() {
        return new DatosComplejo(nombre, descripcion, direccion, ciudad, latitud, longitud,
                horaApertura, horaCierre, fotos);
    }
}
