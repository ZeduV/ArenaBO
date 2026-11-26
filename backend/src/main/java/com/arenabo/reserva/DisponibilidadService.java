package com.arenabo.reserva;

import com.arenabo.cancha.Cancha;
import com.arenabo.cancha.CanchaService;
import com.arenabo.complejo.Complejo;
import com.arenabo.complejo.ComplejoService;
import com.arenabo.reserva.dto.FranjaDto;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Única fuente de verdad sobre "¿este horario está libre?" (reservas y bloqueos). */
@Service
public class DisponibilidadService {

    private final ReservaRepository reservas;
    private final BloqueoRepository bloqueos;
    private final CanchaService canchaService;
    private final ComplejoService complejoService;
    private final Clock reloj;

    public DisponibilidadService(ReservaRepository reservas, BloqueoRepository bloqueos,
                                 CanchaService canchaService, ComplejoService complejoService, Clock reloj) {
        this.reservas = reservas;
        this.bloqueos = bloqueos;
        this.canchaService = canchaService;
        this.complejoService = complejoService;
        this.reloj = reloj;
    }

    @Transactional(readOnly = true)
    public boolean estaLibre(Long canchaId, LocalDateTime inicio, LocalDateTime fin) {
        return !reservas.existeSolape(canchaId, inicio, fin) && !bloqueos.existeSolape(canchaId, inicio, fin);
    }

    /** Franjas de una hora de un día, con su disponibilidad y el motivo si no está libre. */
    @Transactional(readOnly = true)
    public List<FranjaDto> franjas(Long canchaId, LocalDate fecha) {
        Cancha cancha = canchaService.obtenerPublica(canchaId);
        Complejo complejo = complejoService.obtenerAprobado(cancha.getComplejoId());
        LocalDateTime inicioDia = fecha.atTime(complejo.getHoraApertura());
        LocalDateTime finDia = fecha.atTime(complejo.getHoraCierre());
        List<Reserva> ocupadas = reservas.buscarSolapadas(canchaId, inicioDia, finDia);
        List<BloqueoCancha> bloqueadas = bloqueos.buscarSolapados(canchaId, inicioDia, finDia);
        LocalDateTime ahora = LocalDateTime.now(reloj);

        List<FranjaDto> franjas = new ArrayList<>();
        for (LocalDateTime inicio = inicioDia; inicio.plusHours(1).compareTo(finDia) <= 0; inicio = inicio.plusHours(1)) {
            franjas.add(construirFranja(inicio, inicio.plusHours(1), ocupadas, bloqueadas, ahora));
        }
        return franjas;
    }

    private FranjaDto construirFranja(LocalDateTime inicio, LocalDateTime fin, List<Reserva> ocupadas,
                                      List<BloqueoCancha> bloqueadas, LocalDateTime ahora) {
        String motivo = null;
        if (!inicio.isAfter(ahora)) {
            motivo = "PASADO";
        } else if (ocupadas.stream().anyMatch(r -> r.getInicio().isBefore(fin) && r.getFin().isAfter(inicio))) {
            motivo = "OCUPADO";
        } else if (bloqueadas.stream().anyMatch(b -> b.getInicio().isBefore(fin) && b.getFin().isAfter(inicio))) {
            motivo = "BLOQUEADO";
        }
        return new FranjaDto(inicio.toLocalTime(), fin.toLocalTime(), motivo == null, motivo);
    }
}
