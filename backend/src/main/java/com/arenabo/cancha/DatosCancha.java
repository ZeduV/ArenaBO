package com.arenabo.cancha;

import com.arenabo.deporte.Deporte;
import java.math.BigDecimal;
import java.util.List;

public record DatosCancha(String nombre, Deporte deporte, BigDecimal precioHora, String descripcion,
                          List<String> fotos) {
}

