package com.arenabo.estadistica;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record EstadisticasComplejoDto(long totalReservas, BigDecimal ingresos, double porcentajeOcupacion,
                                      List<ReservasPorFecha> reservasPorFecha,
                                      List<CanchaSolicitada> canchasMasSolicitadas) {

    public record ReservasPorFecha(LocalDate fecha, long cantidad) {
    }

    public record CanchaSolicitada(Long canchaId, String nombre, long reservas) {
    }
}

