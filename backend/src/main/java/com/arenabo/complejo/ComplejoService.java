package com.arenabo.complejo;

import com.arenabo.exception.RecursoNoEncontradoException;
import com.arenabo.exception.ReglaNegocioException;
import com.arenabo.security.PermisoComplejo;
import com.arenabo.usuario.PerfilService;
import com.arenabo.usuario.UsuarioActual;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Casos de uso de complejos. Es el punto de verificación de pertenencia para los demás módulos. */
@Service
public class ComplejoService {

    private final ComplejoRepository complejos;
    private final PerfilService perfilService;
    private final PermisoComplejo permisos;

    public ComplejoService(ComplejoRepository complejos, PerfilService perfilService, PermisoComplejo permisos) {
        this.complejos = complejos;
        this.perfilService = perfilService;
        this.permisos = permisos;
    }

    @Transactional
    public Complejo crear(DatosComplejo datos, UUID administradorId) {
        if (administradorId != null) {
            perfilService.exigirAdministradorDeComplejo(administradorId);
        }
        return complejos.save(Complejo.crear(datos, administradorId));
    }

    @Transactional
    public Complejo actualizar(UsuarioActual usuario, Long id, DatosComplejo datos) {
        Complejo complejo = obtenerAdministrable(usuario, id);
        complejo.actualizar(datos);
        return complejo;
    }

    @Transactional(readOnly = true)
    public Complejo obtener(Long id) {
        return complejos.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Complejo", id));
    }

    /** Vista pública: un complejo no aprobado no existe para clientes. */
    @Transactional(readOnly = true)
    public Complejo obtenerAprobado(Long id) {
        Complejo complejo = obtener(id);
        if (!complejo.estaAprobado()) {
            throw new RecursoNoEncontradoException("Complejo", id);
        }
        return complejo;
    }

    /** Devuelve el complejo solo si el usuario puede administrarlo; si no, lanza 403. */
    @Transactional(readOnly = true)
    public Complejo obtenerAdministrable(UsuarioActual usuario, Long id) {
        Complejo complejo = obtener(id);
        permisos.verificarAdministracion(usuario, complejo.getAdministradorId());
        return complejo;
    }

    @Transactional(readOnly = true)
    public List<Complejo> listarAprobados() {
        return complejos.findByEstadoOrderByNombre(EstadoComplejo.APROBADO);
    }

    @Transactional(readOnly = true)
    public List<Complejo> listarAdministrables(UsuarioActual usuario) {
        return usuario.esSuperadmin()
                ? complejos.findAllByOrderByNombre()
                : complejos.findByAdministradorIdOrderByNombre(usuario.id());
    }

    @Transactional(readOnly = true)
    public List<Complejo> listarTodos() {
        return complejos.findAllByOrderByNombre();
    }

    @Transactional
    public Complejo aprobar(Long id) {
        Complejo complejo = obtener(id);
        if (complejo.getAdministradorId() == null) {
            throw new ReglaNegocioException("Asigna un administrador antes de aprobar el complejo");
        }
        complejo.aprobar();
        return complejo;
    }

    @Transactional
    public Complejo suspender(Long id) {
        Complejo complejo = obtener(id);
        complejo.suspender();
        return complejo;
    }

    @Transactional
    public Complejo asignarAdministrador(Long id, UUID administradorId) {
        perfilService.exigirAdministradorDeComplejo(administradorId);
        Complejo complejo = obtener(id);
        complejo.asignarAdministrador(administradorId);
        return complejo;
    }

    @Transactional(readOnly = true)
    public long contarAprobados() {
        return complejos.countByEstado(EstadoComplejo.APROBADO);
    }
}
