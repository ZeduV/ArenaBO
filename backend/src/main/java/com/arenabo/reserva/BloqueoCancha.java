package com.arenabo.reserva;

import com.arenabo.exception.ReglaNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Intervalo en el que una cancha no se puede reservar (p. ej. mantenimiento). */
@Entity
@Table(name = "bloqueo_cancha")
public class BloqueoCancha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cancha_id", nullable = false, updatable = false)
    private Long canchaId;

    @Column(nullable = false)
    private LocalDateTime inicio;

    @Column(nullable = false)
    private LocalDateTime fin;

    private String motivo;

    protected BloqueoCancha() {
        // requerido por JPA
    }

    public BloqueoCancha(Long canchaId, LocalDateTime inicio, LocalDateTime fin, String motivo) {
        if (canchaId == null || inicio == null || fin == null || !inicio.isBefore(fin)) {
            throw new ReglaNegocioException("El bloqueo requiere una cancha y un intervalo válido");
        }
        this.canchaId = canchaId;
        this.inicio = inicio;
        this.fin = fin;
        this.motivo = motivo;
    }

    public Long getId() {
        return id;
    }

    public Long getCanchaId() {
        return canchaId;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public LocalDateTime getFin() {
        return fin;
    }

    public String getMotivo() {
        return motivo;
    }
}
