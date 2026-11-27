package com.arenabo.pago;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class EstadoPagoConverter implements AttributeConverter<EstadoPago, String> {

    @Override
    public String convertToDatabaseColumn(EstadoPago estado) {
        return estado == null ? null : estado.name().toLowerCase();
    }

    @Override
    public EstadoPago convertToEntityAttribute(String valor) {
        return valor == null ? null : EstadoPago.valueOf(valor.toUpperCase());
    }
}

