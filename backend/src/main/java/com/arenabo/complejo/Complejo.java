package com.arenabo.complejo;

import com.arenabo.exception.ReglaNegocioException;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Complejo deportivo. Protege sus invariantes: horario coherente, nombre obligatorio y
 * transiciones de estado válidas. No expone setters.
 */
@Entity
@Table(name = "complejo")
public class Complejo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    private String descripcion;

    @Column(name = "ubicacion", nullable = false)
    private String direccion;

    @Column(nullable = false)
    private String ciudad;

    private Double latitud;

    private Double longitud;

    @Column(name = "hora_apertura", nullable = false)
    private LocalTime horaApertura;

    @Column(name = "hora_cierre", nullable = false)
    private LocalTime horaCierre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoComplejo estado;

    @Column(name = "administrador_id")
    private UUID administradorId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "complejo_foto", joinColumns = @JoinColumn(name = "complejo_id"))
    @Column(name = "url")
    private List<String> fotos = new ArrayList<>();

    protected Complejo() {
        // requerido por JPA
    }

    /** Un complejo nuevo queda PENDIENTE hasta que el superadministrador lo apruebe. */
    public static Complejo crear(DatosComplejo datos, UUID administradorId) {
        Complejo complejo = new Complejo();
        complejo.aplicar(datos);
        complejo.estado = EstadoComplejo.PENDIENTE;
        complejo.administradorId = administradorId;
        return complejo;
    }

    public void actualizar(DatosComplejo datos) {
        aplicar(datos);
    }

    private void aplicar(DatosComplejo datos) {
        if (datos == null) {
            throw new ReglaNegocioException("Los datos del complejo son obligatorios");
        }
        exigirTexto(datos.nombre(), "El nombre del complejo es obligatorio");
        exigirTexto(datos.direccion(), "La dirección es obligatoria");
        exigirTexto(datos.ciudad(), "La ciudad es obligatoria");
        if (datos.horaApertura() == null || datos.horaCierre() == null
                || !datos.horaApertura().isBefore(datos.horaCierre())) {
            throw new ReglaNegocioException("La hora de apertura debe ser anterior a la de cierre");
        }
        validarCoordenadas(datos.latitud(), datos.longitud());
        this.nombre = datos.nombre().trim();
        this.descripcion = datos.descripcion();
        this.direccion = datos.direccion().trim();
        this.ciudad = datos.ciudad().trim();
        this.latitud = datos.latitud();
        this.longitud = datos.longitud();
        this.horaApertura = datos.horaApertura();
        this.horaCierre = datos.horaCierre();
        this.fotos = datos.fotos() == null ? new ArrayList<>() : new ArrayList<>(datos.fotos());
    }

    public void aprobar() {
        this.estado = EstadoComplejo.APROBADO;
    }

    public void suspender() {
        this.estado = EstadoComplejo.SUSPENDIDO;
    }

    public void asignarAdministrador(UUID nuevoAdministradorId) {
        if (nuevoAdministradorId == null) {
            throw new ReglaNegocioException("El administrador es obligatorio");
        }
        this.administradorId = nuevoAdministradorId;
    }

    public boolean estaAprobado() {
        return estado == EstadoComplejo.APROBADO;
    }

    /** ¿El intervalo [inicio, fin] cabe dentro del horario de funcionamiento? */
    public boolean abreEntre(LocalTime inicio, LocalTime fin) {
        return !inicio.isBefore(horaApertura) && !fin.isAfter(horaCierre);
    }

    private static void exigirTexto(String valor, String mensaje) {
        if (valor == null || valor.isBlank()) {
            throw new ReglaNegocioException(mensaje);
        }
    }

    private static void validarCoordenadas(Double lat, Double lng) {
        if ((lat == null) != (lng == null)) {
            throw new ReglaNegocioException("Latitud y longitud deben indicarse juntas");
        }
        if (lat != null && (lat < -90 || lat > 90 || lng < -180 || lng > 180)) {
            throw new ReglaNegocioException("Coordenadas fuera de rango");
        }
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getCiudad() {
        return ciudad;
    }

    public Double getLatitud() {
        return latitud;
    }

    public Double getLongitud() {
        return longitud;
    }

    public LocalTime getHoraApertura() {
        return horaApertura;
    }

    public LocalTime getHoraCierre() {
        return horaCierre;
    }

    public EstadoComplejo getEstado() {
        return estado;
    }

    public UUID getAdministradorId() {
        return administradorId;
    }

    public List<String> getFotos() {
        return Collections.unmodifiableList(fotos);
    }
}
