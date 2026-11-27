package com.arenabo.busqueda;

import com.arenabo.complejo.dto.ComplejoDto;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/complejos")
public class BusquedaController {

    private final BusquedaComplejoService busqueda;

    public BusquedaController(BusquedaComplejoService busqueda) {
        this.busqueda = busqueda;
    }

    @GetMapping
    public List<ComplejoDto> buscar(
            @RequestParam(required = false) String ciudad,
            @RequestParam(required = false) Long deporteId,
            @RequestParam(required = false) BigDecimal precioMin,
            @RequestParam(required = false) BigDecimal precioMax,
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required = false) @DateTimeFormat(pattern = "HH:mm") LocalTime hora) {
        return busqueda.buscar(new FiltroBusqueda(ciudad, deporteId, precioMin, precioMax, texto, fecha, hora));
    }

    @GetMapping("/{id}")
    public ComplejoDto detalle(@PathVariable Long id) {
        return busqueda.detalle(id);
    }
}

