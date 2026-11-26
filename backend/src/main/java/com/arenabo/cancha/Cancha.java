package com.arenabo.cancha;

import com.arenabo.deporte.Deporte;
import com.arenabo.exception.ReglaNegocioException;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Cancha de un complejo. Referencia al complejo por id (no por objeto) para mantener
 * los módulos desacoplados. Invariante: precio por hora siempre positivo.
 */
@Entity
@Table(name = "cancha")
public class Cancha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "canchaid")
    private Long id;

    @Column(name = "complejoid", nullable = false, updatable = false)
    private Long complejoId;

    @Column(nullable = false)
    private String nombre;

    @ManyToOne(optional = false)
    @JoinColumn(name = "deporte_id")
    private Deporte deporte;

    @Column(name = "precio_hora", nullable = false)
    private BigDecimal precioHora;

    private String descripcion;

    @Column(nullable = false)
    private boolean activa = true;

    @ElementCollection
    @CollectionTable(name = "cancha_foto", joinColumns = @JoinColumn(name = "cancha_id"))
    @Column(name = "url")
    private List<String> fotos = new ArrayList<>();

    protected Cancha() {
        // requerido por JPA
    }

    public static Cancha crear(Long complejoId, DatosCancha datos) {
        if (complejoId == null) {
            throw new ReglaNegocioException("La cancha debe pertenecer a un complejo");
        }
        Cancha cancha = new Cancha();
        cancha.complejoId = complejoId;
        cancha.aplicar(datos);
        return cancha;
    }

    public void actualizar(DatosCancha datos) {
        aplicar(datos);
    }

    public void desactivar() {
        this.activa = false;
    }

    /** Costo total de alquilar la cancha durante {@code horas} horas. */
    public BigDecimal costoPara(int horas) {
        if (horas <= 0) {
            throw new ReglaNegocioException("La cantidad de horas debe ser positiva");
        }
        return precioHora.multiply(BigDecimal.valueOf(horas));
    }

    private void aplicar(DatosCancha datos) {
        if (datos == null || datos.nombre() == null || datos.nombre().isBlank()) {
            throw new ReglaNegocioException("El nombre de la cancha es obligatorio");
        }
        if (datos.deporte() == null) {
            throw new ReglaNegocioException("El deporte es obligatorio");
        }
        if (datos.precioHora() == null || datos.precioHora().signum() <= 0) {
            throw new ReglaNegocioException("El precio por hora debe ser mayor que cero");
        }
        this.nombre = datos.nombre().trim();
        this.deporte = datos.deporte();
        this.precioHora = datos.precioHora();
        this.descripcion = datos.descripcion();
        this.fotos = datos.fotos() == null ? new ArrayList<>() : new ArrayList<>(datos.fotos());
        this.activa = true;
    }

    public Long getId() {
        return id;
    }

    public Long getComplejoId() {
        return complejoId;
    }

    public String getNombre() {
        return nombre;
    }

    public Deporte getDeporte() {
        return deporte;
    }

    public BigDecimal getPrecioHora() {
        return precioHora;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public boolean isActiva() {
        return activa;
    }

    public List<String> getFotos() {
        return Collections.unmodifiableList(fotos);
    }
}
