package com.arenabo.reserva;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.arenabo.exception.ReglaNegocioException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Prueba de encapsulamiento: el estado solo cambia por transiciones válidas. */
class ReservaTest {

    private static final LocalDateTime AHORA = LocalDateTime.of(2030, 1, 10, 8, 0);
    private static final LocalDateTime INICIO = LocalDateTime.of(2030, 1, 10, 18, 0);

    private Reserva nueva() {
        return Reserva.solicitar(1L, 1L, UUID.randomUUID(), INICIO, INICIO.plusHours(1), BigDecimal.TEN, AHORA);
    }

    @Test
    void reservaNuevaQuedaPendiente() {
        assertEquals(EstadoReserva.PENDIENTE, nueva().getEstado());
    }

    @Test
    void rechazaIntervaloInvalido() {
        assertThrows(ReglaNegocioException.class, () ->
                Reserva.solicitar(1L, 1L, UUID.randomUUID(), INICIO, INICIO, BigDecimal.TEN, AHORA));
    }

    @Test
    void rechazaMontoNoPositivo() {
        assertThrows(ReglaNegocioException.class, () ->
                Reserva.solicitar(1L, 1L, UUID.randomUUID(), INICIO, INICIO.plusHours(1), BigDecimal.ZERO, AHORA));
    }

    @Test
    void noSePuedeCancelarDosVeces() {
        Reserva reserva = nueva();
        reserva.cancelar();
        assertThrows(ReglaNegocioException.class, reserva::cancelar);
    }

    @Test
    void noSeFinalizaAntesDeTerminar() {
        Reserva reserva = nueva();
        reserva.confirmar();
        assertThrows(ReglaNegocioException.class, () -> reserva.finalizar(INICIO));
        reserva.finalizar(INICIO.plusHours(1));
        assertEquals(EstadoReserva.FINALIZADA, reserva.getEstado());
    }

    @Test
    void reservaManualNaceConfirmadaYExigeContacto() {
        Reserva manual = Reserva.manual(1L, 1L, "Juan", "70000000", INICIO, INICIO.plusHours(1), BigDecimal.TEN, AHORA);
        assertEquals(EstadoReserva.CONFIRMADA, manual.getEstado());
        assertThrows(ReglaNegocioException.class, () ->
                Reserva.manual(1L, 1L, " ", null, INICIO, INICIO.plusHours(1), BigDecimal.TEN, AHORA));
    }
}
