package com.arenabo.pago;

import java.math.BigDecimal;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Primera versión: el administrador del complejo atestigua el cobro (efectivo, transferencia, QR)
 * aportando una referencia. No simula ninguna pasarela real: sin referencia, no hay confirmación.
 */
@Component
@ConditionalOnProperty(name = "arenabo.pagos.pasarela", havingValue = "manual", matchIfMissing = true)
public class PagoManual implements PasarelaPago {

    @Override
    public ConfirmacionPago verificar(String referencia, BigDecimal monto) {
        boolean hayReferencia = referencia != null && !referencia.isBlank();
        return new ConfirmacionPago(hayReferencia,
                hayReferencia ? "Confirmado manualmente por el administrador" : "Falta la referencia del cobro");
    }
}
