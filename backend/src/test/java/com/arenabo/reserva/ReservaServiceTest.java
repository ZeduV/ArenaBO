package com.arenabo.reserva;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.arenabo.cancha.Cancha;
import com.arenabo.cancha.CanchaService;
import com.arenabo.cancha.DatosCancha;
import com.arenabo.complejo.Complejo;
import com.arenabo.complejo.ComplejoService;
import com.arenabo.complejo.DatosComplejo;
import com.arenabo.deporte.Deporte;
import com.arenabo.exception.AccesoDenegadoException;
import com.arenabo.exception.ConflictoException;
import com.arenabo.exception.ReglaNegocioException;
import com.arenabo.pago.PagoService;
import com.arenabo.reserva.ReservaService.SolicitudManual;
import com.arenabo.reserva.ReservaService.SolicitudReserva;
import com.arenabo.usuario.Rol;
import com.arenabo.usuario.UsuarioActual;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

/** Pruebas unitarias del flujo de reservas con todas las dependencias simuladas (Mockito). */
@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    private static final ZoneId ZONA = ZoneId.of("America/La_Paz");
    private static final Clock RELOJ = Clock.fixed(
            LocalDateTime.of(2030, 1, 10, 12, 0).atZone(ZONA).toInstant(), ZONA);
    private static final LocalDateTime INICIO = LocalDateTime.of(2030, 1, 11, 18, 0);

    @Mock ReservaRepository reservas;
    @Mock CanchaService canchaService;
    @Mock ComplejoService complejoService;
    @Mock DisponibilidadService disponibilidad;
    @Mock PagoService pagoService;
    @Spy ValidadorVentanaReserva validador = new ValidadorVentanaReserva(RELOJ, 4);
    @Spy PoliticaCancelacion politica = new PoliticaCancelacion(2);

    ReservaService servicio;

    final UsuarioActual cliente = new UsuarioActual(UUID.randomUUID(), Rol.CLIENTE);
    final UsuarioActual admin = new UsuarioActual(UUID.randomUUID(), Rol.ADMIN_COMPLEJO);
    Complejo complejo;
    Cancha cancha;

    @BeforeEach
    void preparar() {
        servicio = new ReservaService(reservas, canchaService, complejoService, disponibilidad, validador,
                politica, pagoService, RELOJ);
        complejo = Complejo.crear(new DatosComplejo("Arena", null, "Av. 1", "Santa Cruz", null, null,
                LocalTime.of(8, 0), LocalTime.of(22, 0), List.of()), admin.id());
        complejo.aprobar();
        cancha = Cancha.crear(1L, new DatosCancha("Cancha 1", new Deporte("Fútbol"), new BigDecimal("80"), null, List.of()));
        // Las entidades no se persisten en estas pruebas: se simulan los ids que asignaría la base.
        ReflectionTestUtils.setField(complejo, "id", 10L);
        ReflectionTestUtils.setField(cancha, "id", 1L);
    }

    private void cancha_y_complejo_existen() {
        when(canchaService.obtenerActiva(anyLong())).thenReturn(cancha);
        when(complejoService.obtenerAprobado(any())).thenReturn(complejo);
    }

    @Test
    void creaReservaValidaPendienteConMontoYPago() {
        cancha_y_complejo_existen();
        when(disponibilidad.estaLibre(any(), any(), any())).thenReturn(true);
        when(reservas.saveAndFlush(any(Reserva.class))).thenAnswer(i -> i.getArgument(0));

        Reserva reserva = servicio.solicitar(cliente, new SolicitudReserva(1L, INICIO, 2));

        assertEquals(EstadoReserva.PENDIENTE, reserva.getEstado());
        assertEquals(new BigDecimal("160"), reserva.getMonto());
        assertEquals(INICIO.plusHours(2), reserva.getFin());
        verify(pagoService).registrarPendiente(any(), any(), any(), any());
    }

    @Test
    void rechazaFechaPasadaSinTocarLaBaseDeDatos() {
        cancha_y_complejo_existen();
        LocalDateTime pasado = LocalDateTime.of(2030, 1, 9, 18, 0);

        assertThrows(ReglaNegocioException.class,
                () -> servicio.solicitar(cliente, new SolicitudReserva(1L, pasado, 1)));
        verify(reservas, never()).saveAndFlush(any());
    }

    @Test
    void rechazaHorarioOcupado() {
        cancha_y_complejo_existen();
        when(disponibilidad.estaLibre(any(), any(), any())).thenReturn(false);

        assertThrows(ConflictoException.class, () -> servicio.solicitar(cliente, new SolicitudReserva(1L, INICIO, 1)));
        verify(reservas, never()).saveAndFlush(any());
        verify(pagoService, never()).registrarPendiente(any(), any(), any(), any());
    }

    @Test
    void conflictoDeCarreraDetectadoPorLaBaseSeConvierteEnConflicto() {
        cancha_y_complejo_existen();
        when(disponibilidad.estaLibre(any(), any(), any())).thenReturn(true);
        when(reservas.saveAndFlush(any(Reserva.class))).thenThrow(new DataIntegrityViolationException("exclude"));

        assertThrows(ConflictoException.class, () -> servicio.solicitar(cliente, new SolicitudReserva(1L, INICIO, 1)));
    }

    @Test
    void adminPuedeRegistrarReservaManualEnSuComplejo() {
        when(canchaService.obtenerActiva(anyLong())).thenReturn(cancha);
        when(complejoService.obtenerAdministrable(any(), any())).thenReturn(complejo);
        when(disponibilidad.estaLibre(any(), any(), any())).thenReturn(true);
        when(reservas.saveAndFlush(any(Reserva.class))).thenAnswer(i -> i.getArgument(0));

        Reserva reserva = servicio.registrarManual(admin, new SolicitudManual(1L, INICIO, 1, "Juan", "7000"));

        assertEquals(EstadoReserva.CONFIRMADA, reserva.getEstado());
    }

    @Test
    void clienteCancelaConAnticipacionYSePendientesDePagoSeRechazan() {
        Reserva reserva = Reserva.solicitar(1L, 1L, cliente.id(), INICIO, INICIO.plusHours(1), BigDecimal.TEN,
                INICIO.minusDays(2));
        when(reservas.findById(5L)).thenReturn(Optional.of(reserva));

        Reserva cancelada = servicio.cancelar(cliente, 5L);

        assertEquals(EstadoReserva.CANCELADA, cancelada.getEstado());
        verify(pagoService).rechazarPendientesDeReserva(any());
    }

    @Test
    void clienteNoPuedeCancelarSobre_laHoraDeInicio() {
        LocalDateTime cercano = LocalDateTime.of(2030, 1, 10, 13, 0); // 1 h después del "ahora" fijo
        Reserva reserva = Reserva.solicitar(1L, 1L, cliente.id(), cercano, cercano.plusHours(1), BigDecimal.TEN,
                cercano.minusDays(2));
        when(reservas.findById(5L)).thenReturn(Optional.of(reserva));

        assertThrows(ReglaNegocioException.class, () -> servicio.cancelar(cliente, 5L));
        assertTrue(reserva.getEstado() == EstadoReserva.PENDIENTE);
    }

    @Test
    void usuarioAjenoNoPuedeCancelarReservaDeOtro() {
        Reserva reserva = Reserva.solicitar(1L, 1L, UUID.randomUUID(), INICIO, INICIO.plusHours(1), BigDecimal.TEN,
                INICIO.minusDays(2));
        when(reservas.findById(5L)).thenReturn(Optional.of(reserva));
        when(complejoService.obtenerAdministrable(any(), any())).thenThrow(new AccesoDenegadoException("no"));

        assertThrows(AccesoDenegadoException.class, () -> servicio.cancelar(cliente, 5L));
        assertEquals(EstadoReserva.PENDIENTE, reserva.getEstado());
    }

    @Test
    void adminDeOtroComplejoNoPuedeConfirmar() {
        Reserva reserva = Reserva.solicitar(1L, 1L, cliente.id(), INICIO, INICIO.plusHours(1), BigDecimal.TEN,
                INICIO.minusDays(2));
        when(reservas.findById(5L)).thenReturn(Optional.of(reserva));
        when(complejoService.obtenerAdministrable(any(), any())).thenThrow(new AccesoDenegadoException("no"));

        assertThrows(AccesoDenegadoException.class, () -> servicio.confirmar(admin, 5L));
    }
}
