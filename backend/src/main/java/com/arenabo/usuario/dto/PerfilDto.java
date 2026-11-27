package com.arenabo.usuario.dto;

import com.arenabo.usuario.Perfil;
import com.arenabo.usuario.Rol;
import java.util.UUID;

public record PerfilDto(UUID id, String nombre, String apellido, String telefono, String email, Rol rol) {

    public static PerfilDto de(Perfil perfil) {
        return new PerfilDto(perfil.getId(), perfil.getNombre(), perfil.getApellido(), perfil.getTelefono(), perfil.getEmail(), perfil.getRol());
    }
}

