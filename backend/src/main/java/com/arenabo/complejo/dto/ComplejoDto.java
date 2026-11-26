package com.arenabo.complejo.dto;

import com.arenabo.complejo.Complejo;
import com.arenabo.complejo.EstadoComplejo;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

/** precioDesde y deportes solo se rellenan en las consultas públicas (módulo busqueda). */
public record ComplejoDto(Long id, String nombre, String descripcion, String direccion, String ciudad,
                          Double latitud, Double longitud, LocalTime horaApertura, LocalTime horaCierre,
                          EstadoComplejo estado, UUID administradorId, List<String> fotos,
                          BigDecimal precioDesde, List<String> deportes) {

    public static ComplejoDto de(Complejo c) {
        return conResumen(c, null, null);
    }

    public static ComplejoDto conResumen(Complejo c, BigDecimal precioDesde, List<String> deportes) {
        return new ComplejoDto(c.getId(), c.getNombre(), c.getDescripcion(), c.getDireccion(), c.getCiudad(),
                c.getLatitud(), c.getLongitud(), c.getHoraApertura(), c.getHoraCierre(), c.getEstado(),
                c.getAdministradorId(), c.getFotos(), precioDesde, deportes);
    }
}
