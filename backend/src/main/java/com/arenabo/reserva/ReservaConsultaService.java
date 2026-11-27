package com.arenabo.reserva;

import com.arenabo.complejo.ComplejoService;
import com.arenabo.usuario.UsuarioActual;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservaConsultaService {

    private final ReservaRepository reservas;
    private final ComplejoService complejoService;

    public ReservaConsultaService(ReservaRepository reservas, ComplejoService complejoService) {
        this.reservas = reservas;
        this.complejoService = complejoService;
    }

    @Transactional(readOnly = true)
    public List<Reserva> delCliente(UUID clienteId) {
        return reservas.findByClienteIdOrderByInicioDesc(clienteId);
    }

    @Transactional(readOnly = true)
    public List<Reserva> delComplejo(UsuarioActual usuario, Long complejoId, LocalDate fecha) {
        complejoService.obtenerAdministrable(usuario, complejoId);
        if (fecha == null) {
            return reservas.findByComplejoIdOrderByInicioDesc(complejoId);
        }
        return reservas.findByComplejoIdAndInicioGreaterThanEqualAndInicioLessThanOrderByInicio(
                complejoId, fecha.atStartOfDay(), fecha.plusDays(1).atStartOfDay());
    }

    @Transactional(readOnly = true)
    public List<Reserva> ultimas() {
        return reservas.findTop200ByOrderByInicioDesc();
    }

    @Transactional(readOnly = true)
    public List<Reserva> activasEnRango(Long complejoId, LocalDate desde, LocalDate hasta) {
        return reservas.buscarActivasEnRango(complejoId, desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());
    }

    @Transactional(readOnly = true)
    public long contarTodas() {
        return reservas.count();
    }

    @Transactional(readOnly = true)
    public long contarCreadasDesde(java.time.LocalDateTime desde) {
        return reservas.countByCreadaEnGreaterThanEqual(desde);
    }
}

