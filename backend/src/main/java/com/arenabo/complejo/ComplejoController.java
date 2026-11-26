package com.arenabo.complejo;

import com.arenabo.complejo.dto.ComplejoDto;
import com.arenabo.complejo.dto.ComplejoRequest;
import com.arenabo.usuario.UsuarioActual;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Solo traduce HTTP ↔ servicio: ninguna regla de negocio vive aquí. */
@RestController
@RequestMapping("/api")
public class ComplejoController {

    public record AsignarAdministradorRequest(@NotNull UUID administradorId) {
    }

    private final ComplejoService complejoService;

    public ComplejoController(ComplejoService complejoService) {
        this.complejoService = complejoService;
    }

    @GetMapping("/admin/complejos")
    @PreAuthorize("hasAnyRole('ADMIN_COMPLEJO','SUPERADMIN')")
    public List<ComplejoDto> misComplejos(UsuarioActual usuario) {
        return complejoService.listarAdministrables(usuario).stream().map(ComplejoDto::de).toList();
    }

    @PutMapping("/admin/complejos/{id}")
    @PreAuthorize("hasAnyRole('ADMIN_COMPLEJO','SUPERADMIN')")
    public ComplejoDto actualizar(UsuarioActual usuario, @PathVariable Long id,
                                  @Valid @RequestBody ComplejoRequest request) {
        return ComplejoDto.de(complejoService.actualizar(usuario, id, request.aDatos()));
    }

    @GetMapping("/superadmin/complejos")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public List<ComplejoDto> todos() {
        return complejoService.listarTodos().stream().map(ComplejoDto::de).toList();
    }

    @PostMapping("/superadmin/complejos")
    @PreAuthorize("hasRole('SUPERADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ComplejoDto crear(@Valid @RequestBody ComplejoRequest request) {
        return ComplejoDto.de(complejoService.crear(request.aDatos(), request.administradorId()));
    }

    @PostMapping("/superadmin/complejos/{id}/aprobar")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ComplejoDto aprobar(@PathVariable Long id) {
        return ComplejoDto.de(complejoService.aprobar(id));
    }

    @PostMapping("/superadmin/complejos/{id}/suspender")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ComplejoDto suspender(@PathVariable Long id) {
        return ComplejoDto.de(complejoService.suspender(id));
    }

    @PutMapping("/superadmin/complejos/{id}/administrador")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ComplejoDto asignarAdministrador(@PathVariable Long id,
                                            @Valid @RequestBody AsignarAdministradorRequest request) {
        return ComplejoDto.de(complejoService.asignarAdministrador(id, request.administradorId()));
    }
}
