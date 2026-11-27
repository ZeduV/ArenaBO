package com.arenabo.reserva;

import com.arenabo.cancha.CanchaService;
import com.arenabo.complejo.ComplejoService;
import com.arenabo.pago.EstadoPago;
import com.arenabo.pago.PagoService;
import com.arenabo.reserva.dto.ReservaDto;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Convierte entidades Reserva a ReservaDto agregando el nombre de cancha, complejo y estado de pago. */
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
        List<Long> ids = new ArrayList<>();
        for (Reserva r : lista) {
            ids.add(r.getId());
        }
        Map<Long, EstadoPago> pagos = pagoService.estadosPorReserva(ids);
        Map<Long, String> nombresCanchas = new HashMap<>();
        Map<Long, String> nombresComplejos = new HashMap<>();

        List<ReservaDto> resultado = new ArrayList<>();
        for (Reserva r : lista) {
            if (!nombresCanchas.containsKey(r.getCanchaId())) {
                nombresCanchas.put(r.getCanchaId(), canchaService.obtener(r.getCanchaId()).getNombre());
            }
            if (!nombresComplejos.containsKey(r.getComplejoId())) {
                nombresComplejos.put(r.getComplejoId(), complejoService.obtener(r.getComplejoId()).getNombre());
            }
            resultado.add(new ReservaDto(
                    r.getId(),
                    r.getCanchaId(),
                    nombresCanchas.get(r.getCanchaId()),
                    r.getComplejoId(),
                    nombresComplejos.get(r.getComplejoId()),
                    r.getClienteId(),
                    r.getContactoNombre(),
                    r.getContactoTelefono(),
                    r.getInicio(),
                    r.getFin(),
                    r.getMonto(),
                    r.getEstado(),
                    pagos.get(r.getId()),
                    r.getCreadaEn()));
        }
        return resultado;
    }

    public ReservaDto aDto(Reserva reserva) {
        return aDtos(List.of(reserva)).get(0);
    }
}
