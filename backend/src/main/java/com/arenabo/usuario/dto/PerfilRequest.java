package com.arenabo.usuario.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PerfilRequest(
        @NotBlank @Size(max = 120) String nombre,
        @Size(max = 120) String apellido,
        @Size(max = 30) @Pattern(regexp = "^[0-9+\\- ]*$", message = "Teléfono inválido") String telefono) {
}

