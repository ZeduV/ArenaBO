package com.arenabo.reserva;

import com.arenabo.exception.ReglaNegocioException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.arenabo.complejo.Complejo;
import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Valida la ventana temporal pedida (inicio y duración) contra el reloj y el horario del complejo.
 * Clase aparte de ReservaService porque estas reglas cambian por motivos distintos (SRP).
 */
@Component
public class ValidadorVentanaReserva {

    private final Clock reloj;
    private final int horasMaximas;

    public ValidadorVentanaReserva(Clock reloj,
                                   @Value("${arenabo.reservas.horas-maximas-por-reserva:4}") int horasMaximas) {
        this.reloj = reloj;
        this.horasMaximas = horasMaximas;
    }

    /** Devuelve el fin de la reserva si la ventana es válida; si no, lanza ReglaNegocioException. */
    public LocalDateTime validarYCalcularFin(Complejo complejo, LocalDateTime inicio, int horas) {
        if (inicio == null) {
            throw new ReglaNegocioException("La fecha y hora de inicio son obligatorias");
        }
        if (horas < 1 || horas > horasMaximas) {
            throw new ReglaNegocioException("La duración debe estar entre 1 y " + horasMaximas + " horas");
        }
        if (inicio.getMinute() != 0 || inicio.getSecond() != 0 || inicio.getNano() != 0) {
            throw new ReglaNegocioException("Las reservas empiezan en horas exactas");
        }
        if (!inicio.isAfter(LocalDateTime.now(reloj))) {
            throw new ReglaNegocioException("No se puede reservar en una fecha u hora pasada");
        }
        LocalDateTime fin = inicio.plusHours(horas);
        if (!fin.toLocalDate().equals(inicio.toLocalDate())
                || !complejo.abreEntre(inicio.toLocalTime(), fin.toLocalTime())) {
            throw new ReglaNegocioException("El horario solicitado está fuera del horario de funcionamiento");
        }
        return fin;
    }
}
