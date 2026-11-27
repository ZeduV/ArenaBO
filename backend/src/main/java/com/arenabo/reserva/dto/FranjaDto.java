package com.arenabo.reserva.dto;

import java.time.LocalTime;

public record FranjaDto(LocalTime horaInicio, LocalTime horaFin, boolean disponible, String motivo) {
}

