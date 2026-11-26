package com.arenabo.reserva;

import com.arenabo.cancha.Cancha;
import com.arenabo.cancha.CanchaService;
import com.arenabo.complejo.Complejo;
import com.arenabo.complejo.ComplejoService;
import com.arenabo.exception.ConflictoException;
import com.arenabo.exception.RecursoNoEncontradoException;
import com.arenabo.exception.ReglaNegocioException;
import com.arenabo.pago.PagoService;
import com.arenabo.usuario.UsuarioActual;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Operaciones sobre reservas. Delega: horario (ValidadorVentanaReserva), disponibilidad
 * (DisponibilidadService), cancelación (PoliticaCancelacion), pagos (PagoService) y
 * permisos (ComplejoService). Aquí solo se orquesta el flujo.
 */
@Service
public class ReservaService {

    public record SolicitudReserva(Long canchaId, LocalDateTime inicio, int horas) {
    }

    public record SolicitudManual(Long canchaId, LocalDateTime inicio, int horas, String contactoNombre,
                                  String contactoTelefono) {
    }

    private static final String HORARIO_OCUPADO = "El horario seleccionado ya no está disponible";

    private final ReservaRepository reservas;
    private final CanchaService canchaService;
    private final ComplejoService complejoService;
    private final DisponibilidadService disponibilidad;
    private final ValidadorVentanaReserva validador;
    private final PoliticaCancelacion politicaCancelacion;
    private final PagoService pagoService;
    private final Clock reloj;

    public ReservaService(ReservaRepository reservas, CanchaService canchaService, ComplejoService complejoService,
                          DisponibilidadService disponibilidad, ValidadorVentanaReserva validador,
                          PoliticaCancelacion politicaCancelacion, PagoService pagoService, Clock reloj) {
        this.reservas = reservas;
        this.canchaService = canchaService;
        this.complejoService = complejoService;
        this.disponibilidad = disponibilidad;
        this.validador = validador;
        this.politicaCancelacion = politicaCancelacion;
        this.pagoService = pagoService;
        this.reloj = reloj;
    }

    @Transactional
    public Reserva solicitar(UsuarioActual usuario, SolicitudReserva solicitud) {
        Cancha cancha = canchaService.obtenerActiva(solicitud.canchaId());
        Complejo complejo = complejoService.obtenerAprobado(cancha.getComplejoId());
        LocalDateTime fin = validador.validarYCalcularFin(complejo, solicitud.inicio(), solicitud.horas());
        Reserva reserva = Reserva.solicitar(cancha.getId(), complejo.getId(), usuario.id(), solicitud.inicio(), fin,
                cancha.costoPara(solicitud.horas()), ahora());
        return guardarSinSolapes(reserva);
    }

    @Transactional
    public Reserva registrarManual(UsuarioActual admin, SolicitudManual solicitud) {
        Cancha cancha = canchaService.obtenerActiva(solicitud.canchaId());
        Complejo complejo = complejoService.obtenerAdministrable(admin, cancha.getComplejoId());
        if (!complejo.estaAprobado()) {
            throw new ReglaNegocioException("El complejo aún no está aprobado para recibir reservas");
        }
        LocalDateTime fin = validador.validarYCalcularFin(complejo, solicitud.inicio(), solicitud.horas());
        Reserva reserva = Reserva.manual(cancha.getId(), complejo.getId(), solicitud.contactoNombre(),
                solicitud.contactoTelefono(), solicitud.inicio(), fin, cancha.costoPara(solicitud.horas()), ahora());
        return guardarSinSolapes(reserva);
    }

    @Transactional
    public Reserva confirmar(UsuarioActual admin, Long reservaId) {
        Reserva reserva = cargarAdministrable(admin, reservaId);
        reserva.confirmar();
        return reserva;
    }

    @Transactional
    public Reserva finalizar(UsuarioActual admin, Long reservaId) {
        Reserva reserva = cargarAdministrable(admin, reservaId);
        reserva.finalizar(ahora());
        return reserva;
    }

    /** El dueño cancela sujeto a la política; el administrador del complejo puede cancelar siempre. */
    @Transactional
    public Reserva cancelar(UsuarioActual usuario, Long reservaId) {
        Reserva reserva = cargar(reservaId);
        if (reserva.esDelCliente(usuario.id())) {
            politicaCancelacion.verificarPuedeCancelar(reserva, ahora());
        } else {
            complejoService.obtenerAdministrable(usuario, reserva.getComplejoId());
        }
        reserva.cancelar();
        pagoService.rechazarPendientesDeReserva(reserva.getId());
        return reserva;
    }

    /**
     * Doble defensa contra reservas duplicadas: verificación previa (mensaje claro) y, ante una
     * carrera entre transacciones, la restricción EXCLUDE de PostgreSQL rechaza el INSERT.
     */
    private Reserva guardarSinSolapes(Reserva reserva) {
        if (!disponibilidad.estaLibre(reserva.getCanchaId(), reserva.getInicio(), reserva.getFin())) {
            throw new ConflictoException(HORARIO_OCUPADO);
        }
        try {
            Reserva guardada = reservas.saveAndFlush(reserva);
            pagoService.registrarPendiente(guardada.getId(), guardada.getComplejoId(), guardada.getClienteId(),
                    guardada.getMonto());
            return guardada;
        } catch (DataIntegrityViolationException carrera) {
            throw new ConflictoException(HORARIO_OCUPADO);
        }
    }

    private Reserva cargar(Long id) {
        return reservas.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Reserva", id));
    }

    private Reserva cargarAdministrable(UsuarioActual admin, Long id) {
        Reserva reserva = cargar(id);
        complejoService.obtenerAdministrable(admin, reserva.getComplejoId());
        return reserva;
    }

    private LocalDateTime ahora() {
        return LocalDateTime.now(reloj);
    }
}
