package com.arenabo.pago;

import java.math.BigDecimal;

public interface PasarelaPago {

    ConfirmacionPago verificar(String referencia, BigDecimal monto);

    record ConfirmacionPago(boolean aprobada, String detalle) {
    }
}

