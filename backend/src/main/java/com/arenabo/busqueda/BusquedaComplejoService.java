package com.arenabo.busqueda;

import com.arenabo.cancha.Cancha;
import com.arenabo.cancha.CanchaService;
import com.arenabo.complejo.Complejo;
import com.arenabo.complejo.ComplejoService;
import com.arenabo.complejo.dto.ComplejoDto;
import com.arenabo.reserva.DisponibilidadService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Búsqueda pública de complejos. Vive en su propio módulo porque combina complejos, canchas y
 * disponibilidad: así ninguno de esos módulos depende de los otros (evita ciclos).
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
        return complejoService.listarAprobados().stream()
                .filter(c -> coincideConComplejo(c, filtro))
                .map(c -> resumir(c, filtro))
                .flatMap(Optional::stream)
                .toList();
    }

    @Transactional(readOnly = true)
    public ComplejoDto detalle(Long id) {
        Complejo complejo = complejoService.obtenerAprobado(id);
        return resumir(complejo, new FiltroBusqueda(null, null, null, null, null, null, null))
                .orElseGet(() -> ComplejoDto.conResumen(complejo, null, List.of()));
    }

    private boolean coincideConComplejo(Complejo c, FiltroBusqueda f) {
        boolean ciudadOk = f.ciudad() == null || f.ciudad().isBlank() || c.getCiudad().equalsIgnoreCase(f.ciudad().trim());
        boolean textoOk = f.texto() == null || f.texto().isBlank()
                || c.getNombre().toLowerCase().contains(f.texto().trim().toLowerCase());
        return ciudadOk && textoOk;
    }

    /** Devuelve el complejo con precio y deportes si alguna de sus canchas cumple los filtros. */
    private Optional<ComplejoDto> resumir(Complejo complejo, FiltroBusqueda filtro) {
        List<Cancha> todas = canchaService.listarActivasSinVerificar(complejo.getId());
        List<Cancha> validas = todas.stream().filter(cumple(filtro, complejo)).toList();
        boolean hayCriteriosDeCancha = filtro.deporteId() != null || filtro.precioMin() != null
                || filtro.precioMax() != null || (filtro.fecha() != null && filtro.hora() != null);
        if (hayCriteriosDeCancha && validas.isEmpty()) {
            return Optional.empty();
        }
        BigDecimal precioDesde = validas.stream().map(Cancha::getPrecioHora).min(Comparator.naturalOrder()).orElse(null);
        List<String> deportes = validas.stream().map(c -> c.getDeporte().getNombre()).distinct().sorted().toList();
        return Optional.of(ComplejoDto.conResumen(complejo, precioDesde, deportes));
    }

    private Predicate<Cancha> cumple(FiltroBusqueda f, Complejo complejo) {
        return cancha -> (f.deporteId() == null || cancha.getDeporte().getId().equals(f.deporteId()))
                && (f.precioMin() == null || cancha.getPrecioHora().compareTo(f.precioMin()) >= 0)
                && (f.precioMax() == null || cancha.getPrecioHora().compareTo(f.precioMax()) <= 0)
                && estaLibre(cancha, f, complejo);
    }

    private boolean estaLibre(Cancha cancha, FiltroBusqueda f, Complejo complejo) {
        if (f.fecha() == null || f.hora() == null) {
            return true;
        }
        LocalDateTime inicio = f.fecha().atTime(f.hora());
        LocalDateTime fin = inicio.plusHours(1);
        return complejo.abreEntre(inicio.toLocalTime(), fin.toLocalTime())
                && disponibilidad.estaLibre(cancha.getId(), inicio, fin);
    }
}
