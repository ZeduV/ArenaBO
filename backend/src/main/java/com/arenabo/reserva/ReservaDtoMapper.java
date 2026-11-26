package com.arenabo.reserva;

import com.arenabo.cancha.Cancha;
import com.arenabo.cancha.CanchaService;
import com.arenabo.complejo.Complejo;
import com.arenabo.complejo.ComplejoService;
import com.arenabo.pago.EstadoPago;
import com.arenabo.pago.PagoService;
import com.arenabo.reserva.dto.ReservaDto;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Arma ReservaDto enriquecidos (nombres y estado de pago) con consultas por lote. */
@Component
public class ReservaDtoMapper {

    private final CanchaService canchaService;
    private final ComplejoService complejoService;
    private final PagoService pagoService;

    public ReservaDtoMapper(CanchaService canchaService, ComplejoService complejoService, PagoService pagoService) {
        this.canchaService = canchaService;
        this.complejoService = complejoService;
        this.pagoService = pagoService;
    }

    @Transactional(readOnly = true)
    public List<ReservaDto> aDtos(List<Reserva> lista) {
        Map<Long, EstadoPago> pagos = pagoService.estadosPorReserva(lista.stream().map(Reserva::getId).toList());
        Map<Long, String> canchas = new HashMap<>();
        Map<Long, String> complejos = new HashMap<>();
        return lista.stream().map(r -> {
            String cancha = canchas.computeIfAbsent(r.getCanchaId(), id -> canchaService.obtener(id).getNombre());
            String complejo = complejos.computeIfAbsent(r.getComplejoId(), id -> complejoService.obtener(id).getNombre());
            return new ReservaDto(r.getId(), r.getCanchaId(), cancha, r.getComplejoId(), complejo, r.getClienteId(),
                    r.getContactoNombre(), r.getContactoTelefono(), r.getInicio(), r.getFin(), r.getMonto(),
                    r.getEstado(), pagos.get(r.getId()), r.getCreadaEn());
        }).toList();
    }

    public ReservaDto aDto(Reserva reserva) {
        return aDtos(List.of(reserva)).get(0);
    }
}
