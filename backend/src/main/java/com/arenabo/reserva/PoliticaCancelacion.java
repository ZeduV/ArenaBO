package com.arenabo.reserva;

import com.arenabo.exception.ReglaNegocioException;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Política de cancelación para clientes: hasta N horas antes del inicio. */
@Component
public class PoliticaCancelacion {

    private final int horasMinimas;

    public PoliticaCancelacion(@Value("${arenabo.reservas.horas-minimas-para-cancelar:2}") int horasMinimas) {
        this.horasMinimas = horasMinimas;
    }

    public void verificarPuedeCancelar(Reserva reserva, LocalDateTime ahora) {
        LocalDateTime limite = reserva.getInicio().minusHours(horasMinimas);
        if (ahora.isAfter(limite)) {
            throw new ReglaNegocioException(
                    "Solo puedes cancelar hasta " + horasMinimas + " horas antes del inicio");
        }
    }
}
