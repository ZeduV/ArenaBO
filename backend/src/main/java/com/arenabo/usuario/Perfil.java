package com.arenabo.usuario;

import com.arenabo.exception.ReglaNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Perfil de aplicación asociado a un usuario de Supabase Auth (mismo UUID).
 * El rol solo puede cambiar mediante {@link #cambiarRol(Rol)}, que protege la invariante
 * "SUPERADMIN no se asigna ni se revoca desde la aplicación".
 */
@Entity
@Table(name = "usuario")
public class Perfil {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String apellido = "";

    private String telefono;

    @Column(nullable = false)
    private String email;

    @Column(name = "rol_id", nullable = false)
    private Rol rol;

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn;

    protected Perfil() {
        // requerido por JPA
    }

    private Perfil(UUID id, String nombre, String apellido, String telefono, String email, LocalDateTime creadoEn) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido == null ? "" : apellido.trim();
        this.telefono = telefono;
        this.email = email;
        this.rol = Rol.CLIENTE;
        this.creadoEn = creadoEn;
    }

    /** Todo perfil nuevo nace como CLIENTE; no existe forma de crearlo con otro rol. */
    public static Perfil nuevoCliente(UUID id, String nombre, String apellido, String telefono, String email,
                                      LocalDateTime ahora) {
        if (id == null) {
            throw new ReglaNegocioException("El identificador del usuario es obligatorio");
        }
        validarTexto(nombre, "El nombre es obligatorio");
        validarTexto(email, "El correo es obligatorio");
        return new Perfil(id, nombre.trim(), apellido, telefono, email.trim(), ahora);
    }

    public void actualizarDatos(String nuevoNombre, String nuevoApellido, String nuevoTelefono) {
        validarTexto(nuevoNombre, "El nombre es obligatorio");
        this.nombre = nuevoNombre.trim();
        this.apellido = nuevoApellido == null ? "" : nuevoApellido.trim();
        this.telefono = nuevoTelefono;
    }

    public void cambiarRol(Rol nuevoRol) {
        if (nuevoRol == null) {
            throw new ReglaNegocioException("El rol es obligatorio");
        }
        if (nuevoRol == Rol.SUPERADMIN) {
            throw new ReglaNegocioException("El rol SUPERADMIN solo se asigna desde el servidor");
        }
        if (this.rol == Rol.SUPERADMIN) {
            throw new ReglaNegocioException("No se puede modificar el rol de un superadministrador");
        }
        this.rol = nuevoRol;
    }

    private static void validarTexto(String valor, String mensaje) {
        if (valor == null || valor.isBlank()) {
            throw new ReglaNegocioException(mensaje);
        }
    }

    public UUID getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getEmail() {
        return email;
    }

    public Rol getRol() {
        return rol;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }
}
