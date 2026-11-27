package com.arenabo.reserva;

import com.arenabo.reserva.dto.DisponibilidadDto;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/canchas")
public class DisponibilidadController {

    private final DisponibilidadService disponibilidad;

    public DisponibilidadController(DisponibilidadService disponibilidad) {
        this.disponibilidad = disponibilidad;
    }

    @GetMapping("/{canchaId}/disponibilidad")
    public DisponibilidadDto consultar(@PathVariable Long canchaId,
                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return new DisponibilidadDto(canchaId, fecha, disponibilidad.franjas(canchaId, fecha));
    }
}

