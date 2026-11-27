package com.arenabo.estadistica;

import com.arenabo.usuario.UsuarioActual;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class EstadisticaController {

    private final EstadisticaService estadisticaService;

    public EstadisticaController(EstadisticaService estadisticaService) {
        this.estadisticaService = estadisticaService;
    }

    @GetMapping("/admin/complejos/{complejoId}/estadisticas")
    @PreAuthorize("hasAnyRole('ADMIN_COMPLEJO','SUPERADMIN')")
    public EstadisticasComplejoDto deComplejo(UsuarioActual usuario, @PathVariable Long complejoId,
                                              @RequestParam(required = false)
                                              @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                              @RequestParam(required = false)
                                              @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return estadisticaService.deComplejo(usuario, complejoId, desde, hasta);
    }

    @GetMapping("/superadmin/estadisticas")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public EstadisticasGeneralesDto generales() {
        return estadisticaService.generales();
    }
}

