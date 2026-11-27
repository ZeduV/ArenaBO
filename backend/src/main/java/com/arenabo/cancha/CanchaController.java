package com.arenabo.cancha;

import com.arenabo.cancha.dto.CanchaDto;
import com.arenabo.cancha.dto.CanchaRequest;
import com.arenabo.usuario.UsuarioActual;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CanchaController {

    private final CanchaService canchaService;

    public CanchaController(CanchaService canchaService) {
        this.canchaService = canchaService;
    }

    @GetMapping("/complejos/{complejoId}/canchas")
    public List<CanchaDto> listarActivas(@PathVariable Long complejoId) {
        return canchaService.listarActivas(complejoId).stream().map(CanchaDto::de).toList();
    }

    @GetMapping("/canchas/{id}")
    public CanchaDto detalle(@PathVariable Long id) {
        return CanchaDto.de(canchaService.obtenerPublica(id));
    }

    @GetMapping("/admin/complejos/{complejoId}/canchas")
    @PreAuthorize("hasAnyRole('ADMIN_COMPLEJO','SUPERADMIN')")
    public List<CanchaDto> listarDeComplejo(UsuarioActual usuario, @PathVariable Long complejoId) {
        return canchaService.listarDeComplejo(usuario, complejoId).stream().map(CanchaDto::de).toList();
    }

    @PostMapping("/admin/complejos/{complejoId}/canchas")
    @PreAuthorize("hasAnyRole('ADMIN_COMPLEJO','SUPERADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public CanchaDto crear(UsuarioActual usuario, @PathVariable Long complejoId,
                           @Valid @RequestBody CanchaRequest request) {
        return CanchaDto.de(canchaService.crear(usuario, complejoId, request.aSolicitud()));
    }

    @PutMapping("/admin/canchas/{id}")
    @PreAuthorize("hasAnyRole('ADMIN_COMPLEJO','SUPERADMIN')")
    public CanchaDto actualizar(UsuarioActual usuario, @PathVariable Long id,
                                @Valid @RequestBody CanchaRequest request) {
        return CanchaDto.de(canchaService.actualizar(usuario, id, request.aSolicitud()));
    }

    @DeleteMapping("/admin/canchas/{id}")
    @PreAuthorize("hasAnyRole('ADMIN_COMPLEJO','SUPERADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivar(UsuarioActual usuario, @PathVariable Long id) {
        canchaService.desactivar(usuario, id);
    }
}

