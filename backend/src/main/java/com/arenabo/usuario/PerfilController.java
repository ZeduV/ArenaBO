package com.arenabo.usuario;

import com.arenabo.usuario.dto.CambioRolRequest;
import com.arenabo.usuario.dto.PerfilDto;
import com.arenabo.usuario.dto.PerfilRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PerfilController {

    private final PerfilService perfilService;

    public PerfilController(PerfilService perfilService) {
        this.perfilService = perfilService;
    }

    /** Crea el perfil CLIENTE tras el registro en Supabase Auth. El rol nunca viene del cliente. */
    @PostMapping("/perfiles/me")
    @ResponseStatus(HttpStatus.CREATED)
    public PerfilDto registrar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody PerfilRequest request) {
        UUID id = UUID.fromString(jwt.getSubject());
        return PerfilDto.de(perfilService.registrarSiNoExiste(id, jwt.getClaimAsString("email"),
                request.nombre(), request.apellido(), request.telefono()));
    }

    @GetMapping("/perfiles/me")
    public PerfilDto miPerfil(@AuthenticationPrincipal Jwt jwt) {
        return PerfilDto.de(perfilService.obtener(UUID.fromString(jwt.getSubject())));
    }

    @PutMapping("/perfiles/me")
    public PerfilDto actualizar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody PerfilRequest request) {
        return PerfilDto.de(perfilService.actualizarDatos(UUID.fromString(jwt.getSubject()),
                request.nombre(), request.apellido(), request.telefono()));
    }

    @GetMapping("/superadmin/usuarios")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public List<PerfilDto> listar(@RequestParam(required = false) Rol rol) {
        return perfilService.listar(rol).stream().map(PerfilDto::de).toList();
    }

    @PutMapping("/superadmin/usuarios/{id}/rol")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public PerfilDto cambiarRol(@PathVariable UUID id, @Valid @RequestBody CambioRolRequest request) {
        return PerfilDto.de(perfilService.cambiarRol(id, request.rol()));
    }
}
