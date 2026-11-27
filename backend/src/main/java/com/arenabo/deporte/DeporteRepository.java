package com.arenabo.deporte;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeporteRepository extends JpaRepository<Deporte, Long> {

    List<Deporte> findByActivoTrueOrderByNombre();

    boolean existsByNombreIgnoreCase(String nombre);
}

