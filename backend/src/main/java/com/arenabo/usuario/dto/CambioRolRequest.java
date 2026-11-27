package com.arenabo.usuario.dto;

import com.arenabo.usuario.Rol;
import jakarta.validation.constraints.NotNull;

public record CambioRolRequest(@NotNull Rol rol) {
}

