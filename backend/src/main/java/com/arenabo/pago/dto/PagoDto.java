package com.arenabo.pago.dto;

import com.arenabo.pago.EstadoPago;
import com.arenabo.pago.Pago;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagoDto(Long id, Long reservaId, BigDecimal monto, EstadoPago estado, String metodo,
                      String referencia, LocalDateTime creadoEn, LocalDateTime actualizadoEn) {

    public static PagoDto de(Pago p) {
        return new PagoDto(p.getId(), p.getReservaId(), p.getMonto(), p.getEstado(), p.getMetodo(),
                p.getReferencia(), p.getCreadoEn(), p.getActualizadoEn());
    }
}

