package com.arenabo.reserva;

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
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Reserva de una cancha. Protege sus invariantes: intervalo válido, monto positivo y
 * transiciones de estado permitidas (PENDIENTE → CONFIRMADA → FINALIZADA, y cancelación
 * desde PENDIENTE o CONFIRMADA). El estado solo cambia mediante estos métodos.
 */
@Entity
@Table(name = "reservas")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reservasid")
    private Long id;

    @Column(name = "canchaid", nullable = false, updatable = false)
    private Long canchaId;

    @Column(name = "complejo_id", nullable = false, updatable = false)
    private Long complejoId;

    /** Nulo en reservas manuales de clientes sin cuenta. */
    @Column(name = "usuarioid", updatable = false)
    private UUID clienteId;

    @Column(name = "contacto_nombre")
    private String contactoNombre;

    @Column(name = "contacto_telefono")
    private String contactoTelefono;

    @Column(name = "fecha_hora_inicio", nullable = false, updatable = false)
    private LocalDateTime inicio;

    @Column(name = "fecha_hora_fin", nullable = false, updatable = false)
    private LocalDateTime fin;

    @Column(name = "precio_total", nullable = false, updatable = false)
    private BigDecimal monto;

    @Column(nullable = false)
    private EstadoReserva estado;

    @Column(name = "creada_en", nullable = false, updatable = false)
    private LocalDateTime creadaEn;

    protected Reserva() {
        // requerido por JPA
    }

    /** Reserva hecha por un cliente: queda PENDIENTE hasta que el complejo la confirme. */
    public static Reserva solicitar(Long canchaId, Long complejoId, UUID clienteId, LocalDateTime inicio,
                                    LocalDateTime fin, BigDecimal monto, LocalDateTime ahora) {
        if (clienteId == null) {
            throw new ReglaNegocioException("La reserva requiere un cliente");
        }
        Reserva reserva = base(canchaId, complejoId, inicio, fin, monto, ahora, EstadoReserva.PENDIENTE);
        reserva.clienteId = clienteId;
        return reserva;
    }

    /** Reserva registrada por el administrador (p. ej. cliente presencial): nace CONFIRMADA. */
    public static Reserva manual(Long canchaId, Long complejoId, String contactoNombre, String contactoTelefono,
                                 LocalDateTime inicio, LocalDateTime fin, BigDecimal monto, LocalDateTime ahora) {
        if (contactoNombre == null || contactoNombre.isBlank()) {
            throw new ReglaNegocioException("El nombre de contacto es obligatorio en reservas manuales");
        }
        Reserva reserva = base(canchaId, complejoId, inicio, fin, monto, ahora, EstadoReserva.CONFIRMADA);
        reserva.contactoNombre = contactoNombre.trim();
        reserva.contactoTelefono = contactoTelefono;
        return reserva;
    }

    private static Reserva base(Long canchaId, Long complejoId, LocalDateTime inicio, LocalDateTime fin,
                                BigDecimal monto, LocalDateTime ahora, EstadoReserva estado) {
        if (canchaId == null || complejoId == null) {
            throw new ReglaNegocioException("La reserva requiere cancha y complejo");
        }
        if (inicio == null || fin == null || !inicio.isBefore(fin)) {
            throw new ReglaNegocioException("El inicio debe ser anterior al fin de la reserva");
        }
        if (monto == null || monto.signum() <= 0) {
            throw new ReglaNegocioException("El monto de la reserva debe ser mayor que cero");
        }
        Reserva reserva = new Reserva();
        reserva.canchaId = canchaId;
        reserva.complejoId = complejoId;
        reserva.inicio = inicio;
        reserva.fin = fin;
        reserva.monto = monto;
        reserva.estado = estado;
        reserva.creadaEn = ahora;
        return reserva;
    }

    public void confirmar() {
        if (estado != EstadoReserva.PENDIENTE) {
            throw new ReglaNegocioException("Solo una reserva pendiente puede confirmarse");
        }
        estado = EstadoReserva.CONFIRMADA;
    }

    public void cancelar() {
        if (estado != EstadoReserva.PENDIENTE && estado != EstadoReserva.CONFIRMADA) {
            throw new ReglaNegocioException("La reserva no puede cancelarse en estado " + estado);
        }
        estado = EstadoReserva.CANCELADA;
    }

    public void finalizar(LocalDateTime ahora) {
        if (estado != EstadoReserva.CONFIRMADA) {
            throw new ReglaNegocioException("Solo una reserva confirmada puede finalizarse");
        }
        if (ahora.isBefore(fin)) {
            throw new ReglaNegocioException("La reserva aún no ha terminado");
        }
        estado = EstadoReserva.FINALIZADA;
    }

    public boolean esDelCliente(UUID usuarioId) {
        return clienteId != null && clienteId.equals(usuarioId);
    }

    public long duracionEnHoras() {
        return Duration.between(inicio, fin).toHours();
    }

    public Long getId() {
        return id;
    }

    public Long getCanchaId() {
        return canchaId;
    }

    public Long getComplejoId() {
        return complejoId;
    }

    public UUID getClienteId() {
        return clienteId;
    }

    public String getContactoNombre() {
        return contactoNombre;
    }

    public String getContactoTelefono() {
        return contactoTelefono;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public LocalDateTime getFin() {
        return fin;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public EstadoReserva getEstado() {
        return estado;
    }

    public LocalDateTime getCreadaEn() {
        return creadaEn;
    }
}
