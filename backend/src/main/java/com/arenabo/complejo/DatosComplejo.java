package com.arenabo.complejo;

import java.time.LocalTime;
import java.util.List;

/** Datos editables de un complejo (comando de aplicación, independiente de HTTP). */
public record DatosComplejo(String nombre, String descripcion, String direccion, String ciudad,
                            Double latitud, Double longitud, LocalTime horaApertura, LocalTime horaCierre,
                            List<String> fotos) {
}
