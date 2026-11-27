package com.arenabo.complejo;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplejoRepository extends JpaRepository<Complejo, Long> {

    List<Complejo> findByEstadoOrderByNombre(EstadoComplejo estado);

    List<Complejo> findByAdministradorIdOrderByNombre(UUID administradorId);

    List<Complejo> findAllByOrderByNombre();

    long countByEstado(EstadoComplejo estado);
}

