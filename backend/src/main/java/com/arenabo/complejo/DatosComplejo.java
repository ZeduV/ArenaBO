package com.arenabo.complejo;

import java.time.LocalTime;
import java.util.List;

public record DatosComplejo(String nombre, String descripcion, String direccion, String ciudad,
                            Double latitud, Double longitud, LocalTime horaApertura, LocalTime horaCierre,
                            List<String> fotos) {
}

