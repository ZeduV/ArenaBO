package com.arenabo.estadistica;

import java.math.BigDecimal;

public record EstadisticasGeneralesDto(long usuariosRegistrados, long complejosActivos, long totalReservas,
                                       long reservasUltimos7Dias, BigDecimal ingresosRegistrados) {
}

