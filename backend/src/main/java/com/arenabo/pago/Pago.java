package com.arenabo.pago;

import com.arenabo.exception.ReglaNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Registro de pago de una reserva. Máquina de estados protegida:
 * PENDIENTE → PAGADO | RECHAZADO, PAGADO → REEMBOLSADO. Nunca nace como PAGADO.
 */
@Entity
@Table(name = "pagos")
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reserva_id", nullable = false, updatable = false)
    private Long reservaId;

    @Column(name = "complejo_id", nullable = false, updatable = false)
    private Long complejoId;

    @Column(name = "cliente_id", updatable = false)
    private UUID clienteId;

    @Column(nullable = false, updatable = false)
    private BigDecimal monto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPago estado;

    private String metodo;

    private String referencia;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private LocalDateTime creadoEn;

    @Column(name = "actualizado_en", nullable = false)
    private LocalDateTime actualizadoEn;

    protected Pago() {
        // requerido por JPA
    }

    public static Pago pendiente(Long reservaId, Long complejoId, UUID clienteId, BigDecimal monto,
                                 LocalDateTime ahora) {
        if (reservaId == null || complejoId == null) {
            throw new ReglaNegocioException("El pago debe asociarse a una reserva y a un complejo");
        }
        if (monto == null || monto.signum() <= 0) {
            throw new ReglaNegocioException("El monto del pago debe ser mayor que cero");
        }
        Pago pago = new Pago();
        pago.reservaId = reservaId;
        pago.complejoId = complejoId;
        pago.clienteId = clienteId;
        pago.monto = monto;
        pago.estado = EstadoPago.PENDIENTE;
        pago.creadoEn = ahora;
        pago.actualizadoEn = ahora;
        return pago;
    }

    /** Solo se llama tras una confirmación válida de la pasarela (ver PagoService). */
    public void marcarPagado(String metodo, String referencia, LocalDateTime ahora) {
        exigirEstado(EstadoPago.PENDIENTE, "Solo un pago pendiente puede confirmarse");
        if (metodo == null || metodo.isBlank() || referencia == null || referencia.isBlank()) {
            throw new ReglaNegocioException("Método y referencia son obligatorios para confirmar un pago");
        }
        this.metodo = metodo.trim();
        this.referencia = referencia.trim();
        cambiarEstado(EstadoPago.PAGADO, ahora);
    }

    public void rechazar(LocalDateTime ahora) {
        exigirEstado(EstadoPago.PENDIENTE, "Solo un pago pendiente puede rechazarse");
        cambiarEstado(EstadoPago.RECHAZADO, ahora);
    }

    public void reembolsar(LocalDateTime ahora) {
        exigirEstado(EstadoPago.PAGADO, "Solo un pago realizado puede reembolsarse");
        cambiarEstado(EstadoPago.REEMBOLSADO, ahora);
    }

    public boolean estaPendiente() {
        return estado == EstadoPago.PENDIENTE;
    }

    private void exigirEstado(EstadoPago requerido, String mensaje) {
        if (estado != requerido) {
            throw new ReglaNegocioException(mensaje);
        }
    }

    private void cambiarEstado(EstadoPago nuevo, LocalDateTime ahora) {
        this.estado = nuevo;
        this.actualizadoEn = ahora;
    }

    public Long getId() {
        return id;
    }

    public Long getReservaId() {
        return reservaId;
    }

    public Long getComplejoId() {
        return complejoId;
    }

    public UUID getClienteId() {
        return clienteId;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public EstadoPago getEstado() {
        return estado;
    }

    public String getMetodo() {
        return metodo;
    }

    public String getReferencia() {
        return referencia;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public LocalDateTime getActualizadoEn() {
        return actualizadoEn;
    }
}
