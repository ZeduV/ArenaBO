package com.arenabo.busqueda;

import com.arenabo.cancha.Cancha;
import com.arenabo.cancha.CanchaService;
import com.arenabo.complejo.Complejo;
import com.arenabo.complejo.ComplejoService;
import com.arenabo.complejo.dto.ComplejoDto;
import com.arenabo.reserva.DisponibilidadService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Búsqueda pública de complejos usando bucles y condicionales simples.
 */
@Service
public class BusquedaComplejoService {

    private final ComplejoService complejoService;
    private final CanchaService canchaService;
    private final DisponibilidadService disponibilidad;

    public BusquedaComplejoService(ComplejoService complejoService, CanchaService canchaService,
                                   DisponibilidadService disponibilidad) {
        this.complejoService = complejoService;
        this.canchaService = canchaService;
        this.disponibilidad = disponibilidad;
    }

    @Transactional(readOnly = true)
    public List<ComplejoDto> buscar(FiltroBusqueda filtro) {
        List<ComplejoDto> resultado = new ArrayList<>();
        List<Complejo> aprobados = complejoService.listarAprobados();

        for (Complejo complejo : aprobados) {
            if (!coincideConComplejo(complejo, filtro)) {
                continue;
            }
            ComplejoDto dto = construirResumen(complejo, filtro);
            if (dto != null) {
                resultado.add(dto);
            }
        }
        return resultado;
    }

    @Transactional(readOnly = true)
    public ComplejoDto detalle(Long id) {
        Complejo complejo = complejoService.obtenerAprobado(id);
        FiltroBusqueda sinFiltros = new FiltroBusqueda(null, null, null, null, null, null, null);
        ComplejoDto dto = construirResumen(complejo, sinFiltros);
        if (dto == null) {
            return ComplejoDto.conResumen(complejo, null, List.of());
        }
        return dto;
    }

    private boolean coincideConComplejo(Complejo c, FiltroBusqueda f) {
        if (f.ciudad() != null && !f.ciudad().isBlank()) {
            if (!c.getCiudad().equalsIgnoreCase(f.ciudad().trim())) {
                return false;
            }
        }
        if (f.texto() != null && !f.texto().isBlank()) {
            String buscado = f.texto().trim().toLowerCase();
            if (!c.getNombre().toLowerCase().contains(buscado)) {
                return false;
            }
        }
        return true;
    }

    /** Devuelve el complejo con su precio mínimo y lista de deportes, o null si no cumple los filtros. */
    private ComplejoDto construirResumen(Complejo complejo, FiltroBusqueda filtro) {
        List<Cancha> todas = canchaService.listarActivasSinVerificar(complejo.getId());
        List<Cancha> validas = new ArrayList<>();

        for (Cancha cancha : todas) {
            if (cumpleFiltrosDeCancha(cancha, filtro, complejo)) {
                validas.add(cancha);
            }
        }

        boolean hayFiltroDeCancha = filtro.deporteId() != null
                || filtro.precioMin() != null
                || filtro.precioMax() != null
                || (filtro.fecha() != null && filtro.hora() != null);

        if (hayFiltroDeCancha && validas.isEmpty()) {
            return null;
        }

        BigDecimal precioDesde = null;
        List<String> deportes = new ArrayList<>();

        for (Cancha cancha : validas) {
            if (precioDesde == null || cancha.getPrecioHora().compareTo(precioDesde) < 0) {
                precioDesde = cancha.getPrecioHora();
            }
            String nombreDeporte = cancha.getDeporte().getNombre();
            if (!deportes.contains(nombreDeporte)) {
                deportes.add(nombreDeporte);
            }
        }
        Collections.sort(deportes);

        return ComplejoDto.conResumen(complejo, precioDesde, deportes);
    }

    private boolean cumpleFiltrosDeCancha(Cancha cancha, FiltroBusqueda f, Complejo complejo) {
        if (f.deporteId() != null && !cancha.getDeporte().getId().equals(f.deporteId())) {
            return false;
        }
        if (f.precioMin() != null && cancha.getPrecioHora().compareTo(f.precioMin()) < 0) {
            return false;
        }
        if (f.precioMax() != null && cancha.getPrecioHora().compareTo(f.precioMax()) > 0) {
            return false;
        }
        if (f.fecha() != null && f.hora() != null) {
            LocalDateTime inicio = f.fecha().atTime(f.hora());
            LocalDateTime fin = inicio.plusHours(1);
            if (!complejo.abreEntre(inicio.toLocalTime(), fin.toLocalTime())) {
                return false;
            }
            if (!disponibilidad.estaLibre(cancha.getId(), inicio, fin)) {
                return false;
            }
        }
        return true;
    }
}
