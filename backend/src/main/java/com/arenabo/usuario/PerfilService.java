package com.arenabo.usuario;

import com.arenabo.exception.RecursoNoEncontradoException;
import com.arenabo.exception.ReglaNegocioException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Casos de uso sobre perfiles y roles. No conoce reservas, pagos ni complejos. */
@Service
public class PerfilService {

    private final PerfilRepository perfiles;
    private final Clock reloj;

    public PerfilService(PerfilRepository perfiles, Clock reloj) {
        this.perfiles = perfiles;
        this.reloj = reloj;
    }

    /** Idempotente: si el perfil ya existe lo devuelve sin modificarlo. */
    @Transactional
    public Perfil registrarSiNoExiste(UUID id, String email, String nombre, String apellido, String telefono) {
        return perfiles.findById(id).orElseGet(() ->
                perfiles.save(Perfil.nuevoCliente(id, nombre, apellido, telefono, email, LocalDateTime.now(reloj))));
    }

    @Transactional(readOnly = true)
    public Perfil obtener(UUID id) {
        return perfiles.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Perfil", id));
    }

    @Transactional
    public Perfil actualizarDatos(UUID id, String nombre, String apellido, String telefono) {
        Perfil perfil = obtener(id);
        perfil.actualizarDatos(nombre, apellido, telefono);
        return perfil;
    }

    @Transactional(readOnly = true)
    public List<Perfil> listar(Rol rol) {
        return rol == null ? perfiles.findAllByOrderByNombre() : perfiles.findByRolOrderByNombre(rol);
    }

    @Transactional
    public Perfil cambiarRol(UUID id, Rol nuevoRol) {
        Perfil perfil = obtener(id);
        perfil.cambiarRol(nuevoRol);
        return perfil;
    }

    /** Contrato usado por el módulo de complejos al asignar un administrador. */
    @Transactional(readOnly = true)
    public void exigirAdministradorDeComplejo(UUID id) {
        if (obtener(id).getRol() != Rol.ADMIN_COMPLEJO) {
            throw new ReglaNegocioException("El usuario indicado no tiene el rol ADMIN_COMPLEJO");
        }
    }

    @Transactional(readOnly = true)
    public long contar() {
        return perfiles.count();
    }
}
