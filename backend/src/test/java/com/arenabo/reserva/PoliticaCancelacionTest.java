package com.arenabo.reserva;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.arenabo.exception.ReglaNegocioException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class PoliticaCancelacionTest {

    private final PoliticaCancelacion politica = new PoliticaCancelacion(2);
    private final LocalDateTime inicio = LocalDateTime.of(2030, 1, 11, 18, 0);
    private final Reserva reserva = Reserva.solicitar(1L, 1L, UUID.randomUUID(), inicio, inicio.plusHours(1),
            BigDecimal.TEN, inicio.minusDays(2));

    @Test
    void permiteCancelarConAnticipacion() {
        assertDoesNotThrow(() -> politica.verificarPuedeCancelar(reserva, inicio.minusHours(3)));
        assertDoesNotThrow(() -> politica.verificarPuedeCancelar(reserva, inicio.minusHours(2)));
    }

    @Test
    void rechazaCancelarFueraDeLaPolitica() {
        assertThrows(ReglaNegocioException.class,
                () -> politica.verificarPuedeCancelar(reserva, inicio.minusHours(1)));
    }
}

