package com.arenabo.reserva;

import com.arenabo.reserva.dto.BloqueoDto;
import com.arenabo.usuario.UsuarioActual;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAnyRole('ADMIN_COMPLEJO','SUPERADMIN')")
public class BloqueoController {

    private final BloqueoService bloqueoService;

    public BloqueoController(BloqueoService bloqueoService) {
        this.bloqueoService = bloqueoService;
    }

    @PostMapping("/canchas/{canchaId}/bloqueos")
    @ResponseStatus(HttpStatus.CREATED)
    public BloqueoDto crear(UsuarioActual usuario, @PathVariable Long canchaId,
                            @Valid @RequestBody BloqueoDto.Request request) {
        return BloqueoDto.de(bloqueoService.crear(usuario, canchaId, request.inicio(), request.fin(),
                request.motivo()));
    }

    @GetMapping("/canchas/{canchaId}/bloqueos")
    public List<BloqueoDto> listar(UsuarioActual usuario, @PathVariable Long canchaId) {
        return bloqueoService.listar(usuario, canchaId).stream().map(BloqueoDto::de).toList();
    }

    @DeleteMapping("/bloqueos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(UsuarioActual usuario, @PathVariable Long id) {
        bloqueoService.eliminar(usuario, id);
    }
}

