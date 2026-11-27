package com.arenabo.pago;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PagoRepository extends JpaRepository<Pago, Long> {

    List<Pago> findByClienteIdOrderByCreadoEnDesc(UUID clienteId);

    List<Pago> findByComplejoIdOrderByCreadoEnDesc(Long complejoId);

    List<Pago> findByReservaIdIn(Collection<Long> reservaIds);

    List<Pago> findByReservaId(Long reservaId);

    @Query("select coalesce(sum(p.monto), 0) from Pago p where p.complejoId = :complejoId "
            + "and p.estado = com.arenabo.pago.EstadoPago.PAGADO "
            + "and p.actualizadoEn >= :desde and p.actualizadoEn < :hasta")
    BigDecimal sumarIngresos(@Param("complejoId") Long complejoId, @Param("desde") LocalDateTime desde,
                             @Param("hasta") LocalDateTime hasta);

    @Query("select coalesce(sum(p.monto), 0) from Pago p where p.estado = com.arenabo.pago.EstadoPago.PAGADO")
    BigDecimal sumarIngresosTotales();
}

