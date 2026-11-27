package com.arenabo.security;

import com.arenabo.usuario.Perfil;
import com.arenabo.usuario.PerfilRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/**
 * Convierte un JWT válido de Supabase en una autenticación de Spring.
 * Lee el rol del usuario desde la tabla usuario en la base de datos.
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
            UUID usuarioId = UUID.fromString(jwt.getSubject());
            Optional<Perfil> perfil = perfiles.findById(usuarioId);
            if (perfil.isPresent()) {
                String nombreRol = "ROLE_" + perfil.get().getRol().name();
                return List.of(new SimpleGrantedAuthority(nombreRol));
            }
            return List.of();
        } catch (IllegalArgumentException subjectNoEsUuid) {
            return List.of();
        }
    }
}
