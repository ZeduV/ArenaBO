package com.arenabo.reserva;

public enum EstadoReserva {
    PENDIENTE,
    CONFIRMADA,
    CANCELADA,
    FINALIZADA;

    /** Una reserva cancelada libera el horario; cualquier otra lo ocupa. */
    public boolean ocupaHorario() {
        return this != CANCELADA;
    }
}
