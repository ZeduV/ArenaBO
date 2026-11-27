package com.arenabo.deporte;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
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

@RestController
@RequestMapping("/api")
public class DeporteController {

    public record DeporteDto(Long id, String nombre, boolean activo) {
        static DeporteDto de(Deporte d) {
            return new DeporteDto(d.getId(), d.getNombre(), d.isActivo());
        }
    }

    public record CrearDeporteRequest(@NotBlank @Size(max = 60) String nombre) {
    }

    public record ActualizarDeporteRequest(@NotBlank @Size(max = 60) String nombre, boolean activo) {
    }

    private final DeporteService deporteService;

    public DeporteController(DeporteService deporteService) {
        this.deporteService = deporteService;
    }

    @GetMapping("/deportes")
    public List<DeporteDto> listar() {
        return deporteService.listarActivos().stream().map(DeporteDto::de).toList();
    }

    @PostMapping("/superadmin/deportes")
    @PreAuthorize("hasRole('SUPERADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public DeporteDto crear(@Valid @RequestBody CrearDeporteRequest request) {
        return DeporteDto.de(deporteService.crear(request.nombre()));
    }

    @PutMapping("/superadmin/deportes/{id}")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public DeporteDto actualizar(@PathVariable Long id, @Valid @RequestBody ActualizarDeporteRequest request) {
        return DeporteDto.de(deporteService.actualizar(id, request.nombre(), request.activo()));
    }
}

