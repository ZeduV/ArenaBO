package com.arenabo.pago;

import com.arenabo.pago.dto.PagoDto;
import com.arenabo.usuario.UsuarioActual;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PagoController {

    public record ConfirmarPagoRequest(@NotBlank @Size(max = 40) String metodo,
                                       @NotBlank @Size(max = 120) String referencia) {
    }

    private final PagoService pagoService;

    public PagoController(PagoService pagoService) {
        this.pagoService = pagoService;
    }

    @GetMapping("/pagos/mis")
    @PreAuthorize("hasRole('CLIENTE')")
    public List<PagoDto> misPagos(UsuarioActual usuario) {
        return pagoService.listarDeCliente(usuario.id()).stream().map(PagoDto::de).toList();
    }

    @GetMapping("/admin/complejos/{complejoId}/pagos")
    @PreAuthorize("hasAnyRole('ADMIN_COMPLEJO','SUPERADMIN')")
    public List<PagoDto> pagosDeComplejo(UsuarioActual usuario, @PathVariable Long complejoId) {
        return pagoService.listarDeComplejo(usuario, complejoId).stream().map(PagoDto::de).toList();
    }

    @PostMapping("/admin/pagos/{id}/confirmar")
    @PreAuthorize("hasAnyRole('ADMIN_COMPLEJO','SUPERADMIN')")
    public PagoDto confirmar(UsuarioActual usuario, @PathVariable Long id,
                             @Valid @RequestBody ConfirmarPagoRequest request) {
        return PagoDto.de(pagoService.confirmar(usuario, id, request.metodo(), request.referencia()));
    }

    @PostMapping("/admin/pagos/{id}/rechazar")
    @PreAuthorize("hasAnyRole('ADMIN_COMPLEJO','SUPERADMIN')")
    public PagoDto rechazar(UsuarioActual usuario, @PathVariable Long id) {
        return PagoDto.de(pagoService.rechazar(usuario, id));
    }

    @PostMapping("/admin/pagos/{id}/reembolsar")
    @PreAuthorize("hasAnyRole('ADMIN_COMPLEJO','SUPERADMIN')")
    public PagoDto reembolsar(UsuarioActual usuario, @PathVariable Long id) {
        return PagoDto.de(pagoService.reembolsar(usuario, id));
    }
}

