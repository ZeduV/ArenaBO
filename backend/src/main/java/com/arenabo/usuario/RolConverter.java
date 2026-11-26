package com.arenabo.usuario;

import com.arenabo.exception.ReglaNegocioException;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Traduce el rol de la aplicación al id de la tabla {@code roles} (1 cliente, 2 administrador, 3 superadmin). */
@Converter(autoApply = true)
public class RolConverter implements AttributeConverter<Rol, Short> {

    @Override
    public Short convertToDatabaseColumn(Rol rol) {
        if (rol == null) {
            return null;
        }
        return switch (rol) {
            case CLIENTE -> 1;
            case ADMIN_COMPLEJO -> 2;
            case SUPERADMIN -> 3;
        };
    }

    @Override
    public Rol convertToEntityAttribute(Short id) {
        if (id == null) {
            return null;
        }
        return switch (id) {
            case 1 -> Rol.CLIENTE;
            case 2 -> Rol.ADMIN_COMPLEJO;
            case 3 -> Rol.SUPERADMIN;
            default -> throw new ReglaNegocioException("Rol desconocido en la base de datos: " + id);
        };
    }
}
