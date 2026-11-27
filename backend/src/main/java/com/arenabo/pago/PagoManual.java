package com.arenabo.pago;

import java.math.BigDecimal;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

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

