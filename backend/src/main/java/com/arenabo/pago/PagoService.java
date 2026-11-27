package com.arenabo.pago;

import com.arenabo.complejo.ComplejoService;
import com.arenabo.exception.RecursoNoEncontradoException;
import com.arenabo.exception.ReglaNegocioException;
import com.arenabo.pago.PasarelaPago.ConfirmacionPago;
import com.arenabo.usuario.UsuarioActual;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Registro y seguimiento de pagos. Usa la interfaz PasarelaPago (polimorfismo). */
@Service
public class PagoService {

    private final PagoRepository pagos;
    private final PasarelaPago pasarela;
    private final ComplejoService complejoService;
    private final Clock reloj;

    public PagoService(PagoRepository pagos, PasarelaPago pasarela, ComplejoService complejoService, Clock reloj) {
        this.pagos = pagos;
        this.pasarela = pasarela;
        this.complejoService = complejoService;
        this.reloj = reloj;
    }

    @Transactional
    public Pago registrarPendiente(Long reservaId, Long complejoId, UUID clienteId, BigDecimal monto) {
        return pagos.save(Pago.pendiente(reservaId, complejoId, clienteId, monto, LocalDateTime.now(reloj)));
    }

    /** Un pago solo pasa a PAGADO si la pasarela aprueba la confirmación. */
    @Transactional
    public Pago confirmar(UsuarioActual usuario, Long pagoId, String metodo, String referencia) {
        Pago pago = obtenerAdministrable(usuario, pagoId);
        ConfirmacionPago confirmacion = pasarela.verificar(referencia, pago.getMonto());
        if (!confirmacion.aprobada()) {
            throw new ReglaNegocioException("Pago no confirmado: " + confirmacion.detalle());
        }
        pago.marcarPagado(metodo, referencia, LocalDateTime.now(reloj));
        return pago;
    }

    @Transactional
    public Pago rechazar(UsuarioActual usuario, Long pagoId) {
        Pago pago = obtenerAdministrable(usuario, pagoId);
        pago.rechazar(LocalDateTime.now(reloj));
        return pago;
    }

    @Transactional
    public Pago reembolsar(UsuarioActual usuario, Long pagoId) {
        Pago pago = obtenerAdministrable(usuario, pagoId);
        pago.reembolsar(LocalDateTime.now(reloj));
        return pago;
    }

    /** Al cancelar una reserva, sus pagos pendientes se rechazan automáticamente. */
    @Transactional
    public void rechazarPendientesDeReserva(Long reservaId) {
        LocalDateTime ahora = LocalDateTime.now(reloj);
        List<Pago> pagosDeReserva = pagos.findByReservaId(reservaId);
        for (Pago pago : pagosDeReserva) {
            if (pago.estaPendiente()) {
                pago.rechazar(ahora);
            }
        }
    }

    @Transactional(readOnly = true)
    public List<Pago> listarDeCliente(UUID clienteId) {
        return pagos.findByClienteIdOrderByCreadoEnDesc(clienteId);
    }

    @Transactional(readOnly = true)
    public List<Pago> listarDeComplejo(UsuarioActual usuario, Long complejoId) {
        complejoService.obtenerAdministrable(usuario, complejoId);
        return pagos.findByComplejoIdOrderByCreadoEnDesc(complejoId);
    }

    @Transactional(readOnly = true)
    public Map<Long, EstadoPago> estadosPorReserva(Collection<Long> reservaIds) {
        Map<Long, EstadoPago> resultado = new HashMap<>();
        if (reservaIds.isEmpty()) {
            return resultado;
        }
        for (Pago pago : pagos.findByReservaIdIn(reservaIds)) {
            resultado.putIfAbsent(pago.getReservaId(), pago.getEstado());
        }
        return resultado;
    }

    @Transactional(readOnly = true)
    public BigDecimal ingresos(Long complejoId, LocalDate desde, LocalDate hasta) {
        return pagos.sumarIngresos(complejoId, desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());
    }

    @Transactional(readOnly = true)
    public BigDecimal ingresosTotales() {
        return pagos.sumarIngresosTotales();
    }

    private Pago obtenerAdministrable(UsuarioActual usuario, Long pagoId) {
        Pago pago = pagos.findById(pagoId).orElseThrow(() -> new RecursoNoEncontradoException("Pago", pagoId));
        complejoService.obtenerAdministrable(usuario, pago.getComplejoId());
        return pago;
    }
}
