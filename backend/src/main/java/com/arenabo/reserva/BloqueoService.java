package com.arenabo.reserva;

import com.arenabo.cancha.CanchaService;
import com.arenabo.exception.ConflictoException;
import com.arenabo.exception.RecursoNoEncontradoException;
import com.arenabo.usuario.UsuarioActual;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Bloqueos de horario por mantenimiento. */
@Service
public class BloqueoService {

    private final BloqueoRepository bloqueos;
    private final ReservaRepository reservas;
    private final CanchaService canchaService;

    public BloqueoService(BloqueoRepository bloqueos, ReservaRepository reservas, CanchaService canchaService) {
        this.bloqueos = bloqueos;
        this.reservas = reservas;
        this.canchaService = canchaService;
    }

    @Transactional
    public BloqueoCancha crear(UsuarioActual usuario, Long canchaId, LocalDateTime inicio, LocalDateTime fin,
                               String motivo) {
        canchaService.obtenerAdministrable(usuario, canchaId);
        BloqueoCancha bloqueo = new BloqueoCancha(canchaId, inicio, fin, motivo);
        if (reservas.existeSolape(canchaId, inicio, fin)) {
            throw new ConflictoException("Hay reservas en ese intervalo; cancélalas antes de bloquearlo");
        }
        return bloqueos.save(bloqueo);
    }

    @Transactional(readOnly = true)
    public List<BloqueoCancha> listar(UsuarioActual usuario, Long canchaId) {
        canchaService.obtenerAdministrable(usuario, canchaId);
        return bloqueos.findByCanchaIdOrderByInicio(canchaId);
    }

    @Transactional
    public void eliminar(UsuarioActual usuario, Long bloqueoId) {
        BloqueoCancha bloqueo = bloqueos.findById(bloqueoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Bloqueo", bloqueoId));
        canchaService.obtenerAdministrable(usuario, bloqueo.getCanchaId());
        bloqueos.delete(bloqueo);
    }
}
