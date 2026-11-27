package com.arenabo.reserva;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.arenabo.complejo.Complejo;
import com.arenabo.complejo.DatosComplejo;
import com.arenabo.exception.ReglaNegocioException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.Test;

class ValidadorVentanaReservaTest {

    private static final ZoneId ZONA = ZoneId.of("America/La_Paz");
    private static final Clock RELOJ = Clock.fixed(
            LocalDateTime.of(2030, 1, 10, 12, 0).atZone(ZONA).toInstant(), ZONA);

    private final ValidadorVentanaReserva validador = new ValidadorVentanaReserva(RELOJ, 4);
    private final Complejo complejo = Complejo.crear(new DatosComplejo("Arena", null, "Av. 1", "Santa Cruz",
            null, null, LocalTime.of(8, 0), LocalTime.of(22, 0), List.of()), null);

    @Test
    void aceptaVentanaValidaYCalculaFin() {
        LocalDateTime inicio = LocalDateTime.of(2030, 1, 11, 18, 0);
        assertEquals(inicio.plusHours(2), validador.validarYCalcularFin(complejo, inicio, 2));
    }

    @Test
    void rechazaFechasPasadas() {
        assertThrows(ReglaNegocioException.class, () ->
                validador.validarYCalcularFin(complejo, LocalDateTime.of(2030, 1, 10, 10, 0), 1));
    }

    @Test
    void rechazaFueraDeHorarioDelComplejo() {
        assertThrows(ReglaNegocioException.class, () ->
                validador.validarYCalcularFin(complejo, LocalDateTime.of(2030, 1, 11, 21, 0), 2));
        assertThrows(ReglaNegocioException.class, () ->
                validador.validarYCalcularFin(complejo, LocalDateTime.of(2030, 1, 11, 6, 0), 1));
    }

    @Test
    void rechazaDuracionYHoraNoValidas() {
        LocalDateTime inicio = LocalDateTime.of(2030, 1, 11, 18, 0);
        assertThrows(ReglaNegocioException.class, () -> validador.validarYCalcularFin(complejo, inicio, 0));
        assertThrows(ReglaNegocioException.class, () -> validador.validarYCalcularFin(complejo, inicio, 5));
        assertThrows(ReglaNegocioException.class, () -> validador.validarYCalcularFin(complejo, inicio.plusMinutes(30), 1));
        assertThrows(ReglaNegocioException.class, () -> validador.validarYCalcularFin(complejo, null, 1));
    }

    @Test
    void aceptaTerminarExactamenteAlCierre() {
        assertDoesNotThrow(() -> validador.validarYCalcularFin(complejo, LocalDateTime.of(2030, 1, 11, 21, 0), 1));
    }
}

