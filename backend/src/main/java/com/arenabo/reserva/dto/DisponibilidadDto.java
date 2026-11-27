package com.arenabo.reserva.dto;

import java.time.LocalDate;
import java.util.List;

public record DisponibilidadDto(Long canchaId, LocalDate fecha, List<FranjaDto> franjas) {
}

