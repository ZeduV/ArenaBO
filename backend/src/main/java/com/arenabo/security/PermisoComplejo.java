package com.arenabo.security;

import com.arenabo.exception.AccesoDenegadoException;
import com.arenabo.usuario.UsuarioActual;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class PermisoComplejo {

    public void verificarAdministracion(UsuarioActual usuario, UUID administradorAsignado) {
        if (usuario.esSuperadmin()) {
            return;
        }
        boolean esSuAdministrador = usuario.esAdminComplejo()
                && administradorAsignado != null
                && administradorAsignado.equals(usuario.id());
        if (!esSuAdministrador) {
            throw new AccesoDenegadoException("No administras este complejo");
        }
    }
}

