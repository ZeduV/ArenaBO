package com.arenabo.cancha;

import com.arenabo.complejo.Complejo;
import com.arenabo.complejo.ComplejoService;
import com.arenabo.deporte.DeporteService;
import com.arenabo.exception.RecursoNoEncontradoException;
import com.arenabo.usuario.UsuarioActual;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Casos de uso de canchas. La pertenencia al complejo se delega en ComplejoService. */
@Service
public class CanchaService {

    private final CanchaRepository canchas;
    private final ComplejoService complejoService;
    private final DeporteService deporteService;

    public CanchaService(CanchaRepository canchas, ComplejoService complejoService, DeporteService deporteService) {
        this.canchas = canchas;
        this.complejoService = complejoService;
        this.deporteService = deporteService;
    }

    @Transactional
    public Cancha crear(UsuarioActual usuario, Long complejoId, DatosCanchaSolicitud solicitud) {
        Complejo complejo = complejoService.obtenerAdministrable(usuario, complejoId);
        return canchas.save(Cancha.crear(complejo.getId(), resolver(solicitud)));
    }

    @Transactional
    public Cancha actualizar(UsuarioActual usuario, Long canchaId, DatosCanchaSolicitud solicitud) {
        Cancha cancha = obtenerAdministrable(usuario, canchaId);
        cancha.actualizar(resolver(solicitud));
        return cancha;
    }

    @Transactional
    public void desactivar(UsuarioActual usuario, Long canchaId) {
        obtenerAdministrable(usuario, canchaId).desactivar();
    }

    @Transactional(readOnly = true)
    public List<Cancha> listarActivas(Long complejoId) {
        Complejo complejo = complejoService.obtenerAprobado(complejoId);
        return canchas.findByComplejoIdAndActivaTrueOrderByNombre(complejo.getId());
    }

    @Transactional(readOnly = true)
    public List<Cancha> listarDeComplejo(UsuarioActual usuario, Long complejoId) {
        complejoService.obtenerAdministrable(usuario, complejoId);
        return canchas.findByComplejoIdOrderByNombre(complejoId);
    }

    /** Lista interna sin chequeo de permisos: la usan módulos que ya verificaron el acceso. */
    @Transactional(readOnly = true)
    public List<Cancha> listarActivasSinVerificar(Long complejoId) {
        return canchas.findByComplejoIdAndActivaTrueOrderByNombre(complejoId);
    }

    /** Vista pública de una cancha: debe estar activa y su complejo aprobado. */
    @Transactional(readOnly = true)
    public Cancha obtenerPublica(Long id) {
        Cancha cancha = obtenerActiva(id);
        complejoService.obtenerAprobado(cancha.getComplejoId());
        return cancha;
    }

    @Transactional(readOnly = true)
    public Cancha obtenerActiva(Long id) {
        Cancha cancha = obtener(id);
        if (!cancha.isActiva()) {
            throw new RecursoNoEncontradoException("Cancha", id);
        }
        return cancha;
    }

    @Transactional(readOnly = true)
    public Cancha obtener(Long id) {
        return canchas.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Cancha", id));
    }

    @Transactional(readOnly = true)
    public Cancha obtenerAdministrable(UsuarioActual usuario, Long canchaId) {
        Cancha cancha = obtener(canchaId);
        complejoService.obtenerAdministrable(usuario, cancha.getComplejoId());
        return cancha;
    }

    @Transactional(readOnly = true)
    public long contarActivas(Long complejoId) {
        return canchas.countByComplejoIdAndActivaTrue(complejoId);
    }

    private DatosCancha resolver(DatosCanchaSolicitud s) {
        return new DatosCancha(s.nombre(), deporteService.obtenerActivo(s.deporteId()), s.precioHora(),
                s.descripcion(), s.fotos());
    }

    /** Solicitud con el deporte aún como id; el servicio lo resuelve y valida. */
    public record DatosCanchaSolicitud(String nombre, Long deporteId, BigDecimal precioHora, String descripcion,
                                       List<String> fotos) {
    }
}
