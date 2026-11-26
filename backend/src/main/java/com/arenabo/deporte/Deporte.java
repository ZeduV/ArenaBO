package com.arenabo.deporte;

import com.arenabo.exception.ReglaNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Disciplina deportiva. Es un dato (fila), no un enum: agregar "squash" no exige
 * tocar ni recompilar la lógica de canchas ni de reservas (principio abierto/cerrado).
 */
@Entity
@Table(name = "deporte")
public class Deporte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre;

    @Column(nullable = false)
    private boolean activo = true;

    protected Deporte() {
        // requerido por JPA
    }

    public Deporte(String nombre) {
        renombrar(nombre);
    }

    public void renombrar(String nuevoNombre) {
        if (nuevoNombre == null || nuevoNombre.isBlank()) {
            throw new ReglaNegocioException("El nombre del deporte es obligatorio");
        }
        this.nombre = nuevoNombre.trim();
    }

    public void cambiarEstado(boolean activo) {
        this.activo = activo;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isActivo() {
        return activo;
    }
}
