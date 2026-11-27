package com.arenabo.reserva;

public enum EstadoReserva {
    PENDIENTE,
    CONFIRMADA,
    CANCELADA,
    FINALIZADA;

    public boolean ocupaHorario() {
        return this != CANCELADA;
    }
}

