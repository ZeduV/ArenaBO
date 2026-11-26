package com.arenabo.usuario;

import java.util.UUID;

/**
 * Identidad del usuario autenticado, ya resuelta desde el token y la base de datos.
 * Los servicios la reciben como parámetro: no dependen de Spring Security y son fáciles de probar.
 */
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
