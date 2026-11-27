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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Calcula estadísticas usando bucles y mapas simples. */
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
                agruparPorFecha(reservas),
                calcularCanchasMasSolicitadas(reservas));
    }

    @Transactional(readOnly = true)
    public EstadisticasGeneralesDto generales() {
        LocalDateTime haceUnaSemana = LocalDateTime.now(reloj).minusDays(7);
        return new EstadisticasGeneralesDto(
                perfilService.contar(),
                complejoService.contarAprobados(),
                reservaConsulta.contarTodas(),
                reservaConsulta.contarCreadasDesde(haceUnaSemana),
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

    private double calcularOcupacion(Complejo complejo, List<Reserva> reservas, LocalDate desde, LocalDate hasta) {
        long dias = ChronoUnit.DAYS.between(desde, hasta) + 1;
        long horasDiarias = Duration.between(complejo.getHoraApertura(), complejo.getHoraCierre()).toHours();
        long horasOfrecidas = canchaService.contarActivas(complejo.getId()) * horasDiarias * dias;
        if (horasOfrecidas == 0) {
            return 0.0;
        }
        long horasReservadas = 0;
        for (Reserva r : reservas) {
            horasReservadas += r.duracionEnHoras();
        }
        double porcentaje = 100.0 * horasReservadas / horasOfrecidas;
        return Math.round(Math.min(porcentaje, 100.0) * 10.0) / 10.0;
    }

    private List<ReservasPorFecha> agruparPorFecha(List<Reserva> reservas) {
        Map<LocalDate, Long> conteoPorDia = new TreeMap<>();
        for (Reserva r : reservas) {
            LocalDate fecha = r.getInicio().toLocalDate();
            long actual = conteoPorDia.getOrDefault(fecha, 0L);
            conteoPorDia.put(fecha, actual + 1);
        }

        List<ReservasPorFecha> resultado = new ArrayList<>();
        for (Map.Entry<LocalDate, Long> entrada : conteoPorDia.entrySet()) {
            resultado.add(new ReservasPorFecha(entrada.getKey(), entrada.getValue()));
        }
        return resultado;
    }

    private List<CanchaSolicitada> calcularCanchasMasSolicitadas(List<Reserva> reservas) {
        Map<Long, Long> conteoPorCancha = new HashMap<>();
        for (Reserva r : reservas) {
            long actual = conteoPorCancha.getOrDefault(r.getCanchaId(), 0L);
            conteoPorCancha.put(r.getCanchaId(), actual + 1);
        }

        List<CanchaSolicitada> lista = new ArrayList<>();
        for (Map.Entry<Long, Long> entrada : conteoPorCancha.entrySet()) {
            Long canchaId = entrada.getKey();
            String nombre = canchaService.obtener(canchaId).getNombre();
            lista.add(new CanchaSolicitada(canchaId, nombre, entrada.getValue()));
        }

        lista.sort((a, b) -> Long.compare(b.reservas(), a.reservas()));
        if (lista.size() > TOP_CANCHAS) {
            return lista.subList(0, TOP_CANCHAS);
        }
        return lista;
    }
}
