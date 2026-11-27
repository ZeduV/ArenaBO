package com.arenabo.usuario;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PerfilRepository extends JpaRepository<Perfil, UUID> {

    List<Perfil> findByRolOrderByNombre(Rol rol);

    List<Perfil> findAllByOrderByNombre();
}

