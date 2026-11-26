package com.arenabo.security;

import com.arenabo.usuario.PerfilRepository;
import java.util.List;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Convierte un JWT válido de Supabase en una autenticación de Spring.
 * El rol se lee de la tabla perfil (no de claims del token, que el usuario podría influir),
 * por lo que cambiarlo en la BD surte efecto inmediato. Sin perfil => sin autoridades.
 */
@Component
public class PerfilJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final PerfilRepository perfiles;

    public PerfilJwtAuthenticationConverter(PerfilRepository perfiles) {
        this.perfiles = perfiles;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        return new JwtAuthenticationToken(jwt, autoridadesDe(jwt), jwt.getSubject());
    }

    private List<GrantedAuthority> autoridadesDe(Jwt jwt) {
        try {
            return perfiles.findById(UUID.fromString(jwt.getSubject()))
                    .<List<GrantedAuthority>>map(p -> List.of(new SimpleGrantedAuthority("ROLE_" + p.getRol().name())))
                    .orElse(List.of());
        } catch (IllegalArgumentException subjectNoEsUuid) {
            return List.of();
        }
    }
}
