package com.arenabo.config;

import com.arenabo.security.UsuarioActualResolver;
import java.time.Clock;
import java.time.ZoneId;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AppConfig implements WebMvcConfigurer {

    /** Reloj inyectable: en pruebas se reemplaza por un reloj fijo. */
    @Bean
    public Clock reloj(@Value("${arenabo.zona-horaria:America/La_Paz}") String zona) {
        return Clock.system(ZoneId.of(zona));
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(new UsuarioActualResolver());
    }
}
