package com.arenabo.cancha.dto;

import com.arenabo.cancha.Cancha;
import java.math.BigDecimal;
import java.util.List;

public record CanchaDto(Long id, Long complejoId, String nombre, Long deporteId, String deporte,
                        BigDecimal precioHora, String descripcion, List<String> fotos, boolean activa) {

    public static CanchaDto de(Cancha c) {
        return new CanchaDto(c.getId(), c.getComplejoId(), c.getNombre(), c.getDeporte().getId(),
                c.getDeporte().getNombre(), c.getPrecioHora(), c.getDescripcion(), c.getFotos(), c.isActiva());
    }
}

