package com.arenabo.reserva;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.UUID;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    String SOLAPADAS = "from Reserva r where r.canchaId = :canchaId "
            + "and r.estado <> com.arenabo.reserva.EstadoReserva.CANCELADA "
            + "and r.inicio < :fin and r.fin > :inicio";

    @Query("select count(r) > 0 " + SOLAPADAS)
    boolean existeSolape(@Param("canchaId") Long canchaId, @Param("inicio") LocalDateTime inicio,
                         @Param("fin") LocalDateTime fin);

    @Query("select r " + SOLAPADAS)
    List<Reserva> buscarSolapadas(@Param("canchaId") Long canchaId, @Param("inicio") LocalDateTime inicio,
                                  @Param("fin") LocalDateTime fin);

    List<Reserva> findByClienteIdOrderByInicioDesc(UUID clienteId);

    List<Reserva> findByComplejoIdOrderByInicioDesc(Long complejoId);

    List<Reserva> findByComplejoIdAndInicioGreaterThanEqualAndInicioLessThanOrderByInicio(
            Long complejoId, LocalDateTime desde, LocalDateTime hasta);

    @Query("select r from Reserva r where r.complejoId = :complejoId "
            + "and r.estado <> com.arenabo.reserva.EstadoReserva.CANCELADA "
            + "and r.inicio >= :desde and r.inicio < :hasta")
    List<Reserva> buscarActivasEnRango(@Param("complejoId") Long complejoId, @Param("desde") LocalDateTime desde,
                                       @Param("hasta") LocalDateTime hasta);

    List<Reserva> findTop200ByOrderByInicioDesc();

    long countByCreadaEnGreaterThanEqual(LocalDateTime desde);
}

