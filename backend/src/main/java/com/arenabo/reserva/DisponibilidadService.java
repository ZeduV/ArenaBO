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

/** Verifica si un horario está libre revisando las reservas activas y los bloqueos de la cancha. */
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
        boolean hayReserva = reservas.existeSolape(canchaId, inicio, fin);
        boolean hayBloqueo = bloqueos.existeSolape(canchaId, inicio, fin);
        return !hayReserva && !hayBloqueo;
    }

    /** Franjas de 1 hora para una fecha dada, indicando si cada hora está libre u ocupada. */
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
        LocalDateTime inicio = inicioDia;
        while (inicio.plusHours(1).compareTo(finDia) <= 0) {
            LocalDateTime fin = inicio.plusHours(1);
            franjas.add(construirFranja(inicio, fin, ocupadas, bloqueadas, ahora));
            inicio = fin;
        }
        return franjas;
    }

    private FranjaDto construirFranja(LocalDateTime inicio, LocalDateTime fin, List<Reserva> ocupadas,
                                      List<BloqueoCancha> bloqueadas, LocalDateTime ahora) {
        String motivo = null;
        if (!inicio.isAfter(ahora)) {
            motivo = "PASADO";
        } else if (seCruzaConReserva(inicio, fin, ocupadas)) {
            motivo = "OCUPADO";
        } else if (seCruzaConBloqueo(inicio, fin, bloqueadas)) {
            motivo = "BLOQUEADO";
        }
        return new FranjaDto(inicio.toLocalTime(), fin.toLocalTime(), motivo == null, motivo);
    }

    private boolean seCruzaConReserva(LocalDateTime inicio, LocalDateTime fin, List<Reserva> ocupadas) {
        for (Reserva r : ocupadas) {
            if (r.getInicio().isBefore(fin) && r.getFin().isAfter(inicio)) {
                return true;
            }
        }
        return false;
    }

    private boolean seCruzaConBloqueo(LocalDateTime inicio, LocalDateTime fin, List<BloqueoCancha> bloqueadas) {
        for (BloqueoCancha b : bloqueadas) {
            if (b.getInicio().isBefore(fin) && b.getFin().isAfter(inicio)) {
                return true;
            }
        }
        return false;
    }
}
