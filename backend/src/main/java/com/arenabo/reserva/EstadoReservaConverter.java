package com.arenabo.reserva;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class EstadoReservaConverter implements AttributeConverter<EstadoReserva, String> {

    @Override
    public String convertToDatabaseColumn(EstadoReserva estado) {
        if (estado == null) {
            return null;
        }
        return estado == EstadoReserva.FINALIZADA ? "completada" : estado.name().toLowerCase();
    }

    @Override
    public EstadoReserva convertToEntityAttribute(String valor) {
        if (valor == null) {
            return null;
        }
        return "completada".equals(valor) ? EstadoReserva.FINALIZADA : EstadoReserva.valueOf(valor.toUpperCase());
    }
}

