package com.arenabo.estadistica;

import com.arenabo.cancha.CanchaService;
import com.arenabo.complejo.Complejo;
import com.arenabo.complejo.ComplejoService;
import com.arenabo.estadistica.EstadisticasComplejoDto.CanchaSolicitada;
import com.arenabo.estadistica.EstadisticasComplejoDto.ReservasPorFecha;
import com.arenabo.exception.ReglaNegocioException;
import com.arenabo.pago.PagoService;
import com.arenabo.reserva.Reserva;
import com.arenabo.reserva.ReservaConsultaService;
import com.arenabo.usuario.PerfilService;
import com.arenabo.usuario.UsuarioActual;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Calcula estadísticas combinando los servicios de otros módulos (solo lectura). */
@Service
public class EstadisticaService {

    private static final int DIAS_MAXIMOS = 366;
    private static final int TOP_CANCHAS = 5;

    private final ReservaConsultaService reservaConsulta;
    private final PagoService pagoService;
    private final ComplejoService complejoService;
    private final CanchaService canchaService;
    private final PerfilService perfilService;
    private final Clock reloj;

    public EstadisticaService(ReservaConsultaService reservaConsulta, PagoService pagoService,
                              ComplejoService complejoService, CanchaService canchaService,
                              PerfilService perfilService, Clock reloj) {
        this.reservaConsulta = reservaConsulta;
        this.pagoService = pagoService;
        this.complejoService = complejoService;
        this.canchaService = canchaService;
        this.perfilService = perfilService;
        this.reloj = reloj;
    }

    @Transactional(readOnly = true)
    public EstadisticasComplejoDto deComplejo(UsuarioActual usuario, Long complejoId, LocalDate desde, LocalDate hasta) {
        Complejo complejo = complejoService.obtenerAdministrable(usuario, complejoId);
        LocalDate fin = hasta != null ? hasta : LocalDate.now(reloj);
        LocalDate inicio = desde != null ? desde : fin.minusDays(29);
        validarRango(inicio, fin);

        List<Reserva> reservas = reservaConsulta.activasEnRango(complejoId, inicio, fin);
        return new EstadisticasComplejoDto(
                reservas.size(),
                pagoService.ingresos(complejoId, inicio, fin),
                calcularOcupacion(complejo, reservas, inicio, fin),
                reservasPorFecha(reservas),
                canchasMasSolicitadas(reservas));
    }

    @Transactional(readOnly = true)
    public EstadisticasGeneralesDto generales() {
        LocalDateTime haceUnaSemana = LocalDateTime.now(reloj).minusDays(7);
        return new EstadisticasGeneralesDto(perfilService.contar(), complejoService.contarAprobados(),
                reservaConsulta.contarTodas(), reservaConsulta.contarCreadasDesde(haceUnaSemana),
                pagoService.ingresosTotales());
    }

    private void validarRango(LocalDate desde, LocalDate hasta) {
        if (desde.isAfter(hasta)) {
            throw new ReglaNegocioException("La fecha inicial no puede ser posterior a la final");
        }
        if (ChronoUnit.DAYS.between(desde, hasta) > DIAS_MAXIMOS) {
            throw new ReglaNegocioException("El rango máximo es de " + DIAS_MAXIMOS + " días");
        }
    }

    /** Horas reservadas ÷ horas ofrecidas (canchas activas × horas de apertura × días), en %. */
    private double calcularOcupacion(Complejo complejo, List<Reserva> reservas, LocalDate desde, LocalDate hasta) {
        long dias = ChronoUnit.DAYS.between(desde, hasta) + 1;
        long horasDiarias = Duration.between(complejo.getHoraApertura(), complejo.getHoraCierre()).toHours();
        long horasOfrecidas = canchaService.contarActivas(complejo.getId()) * horasDiarias * dias;
        if (horasOfrecidas == 0) {
            return 0.0;
        }
        long horasReservadas = reservas.stream().mapToLong(Reserva::duracionEnHoras).sum();
        double porcentaje = 100.0 * horasReservadas / horasOfrecidas;
        return Math.round(Math.min(porcentaje, 100.0) * 10.0) / 10.0;
    }

    private List<ReservasPorFecha> reservasPorFecha(List<Reserva> reservas) {
        Map<LocalDate, Long> conteo = reservas.stream()
                .collect(Collectors.groupingBy(r -> r.getInicio().toLocalDate(), TreeMap::new, Collectors.counting()));
        return conteo.entrySet().stream().map(e -> new ReservasPorFecha(e.getKey(), e.getValue())).toList();
    }

    private List<CanchaSolicitada> canchasMasSolicitadas(List<Reserva> reservas) {
        return reservas.stream()
                .collect(Collectors.groupingBy(Reserva::getCanchaId, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue(Comparator.reverseOrder()))
                .limit(TOP_CANCHAS)
                .map(e -> new CanchaSolicitada(e.getKey(), canchaService.obtener(e.getKey()).getNombre(), e.getValue()))
                .toList();
    }
}
