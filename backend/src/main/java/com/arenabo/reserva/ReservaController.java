package com.arenabo.reserva;

import com.arenabo.reserva.dto.CrearReservaRequest;
import com.arenabo.reserva.dto.ReservaDto;
import com.arenabo.reserva.dto.ReservaManualRequest;
import com.arenabo.usuario.UsuarioActual;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Traduce HTTP ↔ servicios de reserva; sin reglas de negocio. */
@RestController
@RequestMapping("/api")
public class ReservaController {

    private static final String ROLES_ADMIN = "hasAnyRole('ADMIN_COMPLEJO','SUPERADMIN')";
    private static final String CUALQUIER_ROL = "hasAnyRole('CLIENTE','ADMIN_COMPLEJO','SUPERADMIN')";

    private final ReservaService reservaService;
    private final ReservaConsultaService consultas;
    private final ReservaDtoMapper mapper;

    public ReservaController(ReservaService reservaService, ReservaConsultaService consultas,
                             ReservaDtoMapper mapper) {
        this.reservaService = reservaService;
        this.consultas = consultas;
        this.mapper = mapper;
    }

    @PostMapping("/reservas")
    @PreAuthorize(CUALQUIER_ROL)
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaDto crear(UsuarioActual usuario, @Valid @RequestBody CrearReservaRequest request) {
        return mapper.aDto(reservaService.solicitar(usuario, request.aSolicitud()));
    }

    @GetMapping("/reservas/mis")
    @PreAuthorize(CUALQUIER_ROL)
    public List<ReservaDto> mias(UsuarioActual usuario) {
        return mapper.aDtos(consultas.delCliente(usuario.id()));
    }

    @PostMapping("/reservas/{id}/cancelar")
    @PreAuthorize(CUALQUIER_ROL)
    public ReservaDto cancelar(UsuarioActual usuario, @PathVariable Long id) {
        return mapper.aDto(reservaService.cancelar(usuario, id));
    }

    @GetMapping("/admin/complejos/{complejoId}/reservas")
    @PreAuthorize(ROLES_ADMIN)
    public List<ReservaDto> delComplejo(UsuarioActual usuario, @PathVariable Long complejoId,
                                        @RequestParam(required = false)
                                        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return mapper.aDtos(consultas.delComplejo(usuario, complejoId, fecha));
    }

    @PostMapping("/admin/reservas")
    @PreAuthorize(ROLES_ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaDto crearManual(UsuarioActual usuario, @Valid @RequestBody ReservaManualRequest request) {
        return mapper.aDto(reservaService.registrarManual(usuario, request.aSolicitud()));
    }

    @PostMapping("/admin/reservas/{id}/confirmar")
    @PreAuthorize(ROLES_ADMIN)
    public ReservaDto confirmar(UsuarioActual usuario, @PathVariable Long id) {
        return mapper.aDto(reservaService.confirmar(usuario, id));
    }

    @PostMapping("/admin/reservas/{id}/cancelar")
    @PreAuthorize(ROLES_ADMIN)
    public ReservaDto cancelarComoAdmin(UsuarioActual usuario, @PathVariable Long id) {
        return mapper.aDto(reservaService.cancelar(usuario, id));
    }

    @PostMapping("/admin/reservas/{id}/finalizar")
    @PreAuthorize(ROLES_ADMIN)
    public ReservaDto finalizar(UsuarioActual usuario, @PathVariable Long id) {
        return mapper.aDto(reservaService.finalizar(usuario, id));
    }

    @GetMapping("/superadmin/reservas")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public List<ReservaDto> todas() {
        return mapper.aDtos(consultas.ultimas());
    }
}
