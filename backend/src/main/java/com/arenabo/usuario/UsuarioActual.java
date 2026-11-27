package com.arenabo.usuario;

import java.util.UUID;

public record UsuarioActual(UUID id, Rol rol) {

    public UsuarioActual {
        if (id == null || rol == null) {
            throw new IllegalArgumentException("Usuario e rol son obligatorios");
        }
    }

    public boolean esSuperadmin() {
        return rol == Rol.SUPERADMIN;
    }

    public boolean esAdminComplejo() {
        return rol == Rol.ADMIN_COMPLEJO;
    }
}

