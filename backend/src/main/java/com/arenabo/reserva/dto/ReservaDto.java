package com.arenabo.reserva.dto;

import com.arenabo.pago.EstadoPago;
import com.arenabo.reserva.EstadoReserva;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ReservaDto(Long id, Long canchaId, String canchaNombre, Long complejoId, String complejoNombre,
                         UUID clienteId, String contactoNombre, String contactoTelefono, LocalDateTime inicio,
                         LocalDateTime fin, BigDecimal monto, EstadoReserva estado, EstadoPago estadoPago,
                         LocalDateTime creadaEn) {
}

