package com.arenabo.busqueda;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/** Criterios opcionales de búsqueda de complejos. Un criterio nulo no filtra. */
public record FiltroBusqueda(String ciudad, Long deporteId, BigDecimal precioMin, BigDecimal precioMax,
                             String texto, LocalDate fecha, LocalTime hora) {
}
