package com.arenabo.reserva;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BloqueoRepository extends JpaRepository<BloqueoCancha, Long> {

    String SOLAPADOS = "from BloqueoCancha b where b.canchaId = :canchaId and b.inicio < :fin and b.fin > :inicio";

    @Query("select count(b) > 0 " + SOLAPADOS)
    boolean existeSolape(@Param("canchaId") Long canchaId, @Param("inicio") LocalDateTime inicio,
                         @Param("fin") LocalDateTime fin);

    @Query("select b " + SOLAPADOS)
    List<BloqueoCancha> buscarSolapados(@Param("canchaId") Long canchaId, @Param("inicio") LocalDateTime inicio,
                                        @Param("fin") LocalDateTime fin);

    List<BloqueoCancha> findByCanchaIdOrderByInicio(Long canchaId);
}

