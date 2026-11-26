package com.arenabo.pago;

import java.math.BigDecimal;

/**
 * Contrato para verificar un pago. PagoService solo conoce esta interfaz: integrar una pasarela
 * boliviana (QR, tarjeta, etc.) es crear una clase nueva que la implemente, sin modificar PagoService.
 */
public interface PasarelaPago {

    /** Verifica con el proveedor que {@code referencia} corresponde a un cobro válido por {@code monto}. */
    ConfirmacionPago verificar(String referencia, BigDecimal monto);

    /** Resultado de la verificación; solo una confirmación aprobada permite marcar el pago como PAGADO. */
    record ConfirmacionPago(boolean aprobada, String detalle) {
    }
}
