package com.arenabo.cancha;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CanchaRepository extends JpaRepository<Cancha, Long> {

    List<Cancha> findByComplejoIdOrderByNombre(Long complejoId);

    List<Cancha> findByComplejoIdAndActivaTrueOrderByNombre(Long complejoId);

    long countByComplejoIdAndActivaTrue(Long complejoId);
}

