package com.uah.peliculas_backend.seguridad;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationEntryPoint;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

@Configuration
class CatalogoSeguridad {
    @Bean
    SecurityFilterChain filtros(HttpSecurity http, UsuariosAutenticacion usuarios) throws Exception {
        CookieCsrfTokenRepository csrf = new CookieCsrfTokenRepository();
        csrf.setCookieName("XSRF-TOKEN-CATALOGO");
        csrf.setHeaderName("X-XSRF-TOKEN-CATALOGO");

        BasicAuthenticationEntryPoint basic = new BasicAuthenticationEntryPoint();
        basic.setRealmName("catalogo");
        AuthenticationEntryPoint entrada = (request, response, error) -> {
            if (error instanceof AuthenticationServiceException) {
                response.sendError(HttpStatus.SERVICE_UNAVAILABLE.value());
            } else {
                basic.commence(request, response, error);
            }
        };

        return http.addFilterBefore(new CatalogoBearerFiltro(usuarios, entrada), BasicAuthenticationFilter.class)
                .sessionManagement(config -> config.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(config -> config.csrfTokenRepository(csrf))
                .exceptionHandling(config -> config.authenticationEntryPoint(entrada))
                .authorizeHttpRequests(reglas -> reglas
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/catalogo/csrf").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/peliculas", "/api/peliculas/**",
                                "/api/actores", "/api/actores/**").permitAll()
                        .requestMatchers("/api/peliculas", "/api/peliculas/**",
                                "/api/actores", "/api/actores/**").hasRole("ADMIN")
                        .anyRequest().denyAll())
                .httpBasic(config -> config.authenticationEntryPoint(entrada))
                .build();
    }
}
