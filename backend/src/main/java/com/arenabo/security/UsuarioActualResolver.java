package com.arenabo.security;

import com.arenabo.usuario.Rol;
import com.arenabo.usuario.UsuarioActual;
import java.util.UUID;
import org.springframework.core.MethodParameter;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/** Permite recibir {@link UsuarioActual} directamente como parámetro en los controladores. */
public class UsuarioActualResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return UsuarioActual.class.equals(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new AccessDeniedException("No autenticado");
        }
        for (GrantedAuthority authority : auth.getAuthorities()) {
            String nombre = authority.getAuthority();
            if (nombre.startsWith("ROLE_")) {
                Rol rol = Rol.valueOf(nombre.substring("ROLE_".length()));
                return new UsuarioActual(UUID.fromString(auth.getName()), rol);
            }
        }
        throw new AccessDeniedException("El usuario no tiene perfil registrado");
    }
}
