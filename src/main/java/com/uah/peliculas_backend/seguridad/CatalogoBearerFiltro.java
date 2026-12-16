package com.uah.peliculas_backend.seguridad;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

class CatalogoBearerFiltro extends OncePerRequestFilter {
    private final UsuariosAutenticacion usuarios;
    private final AuthenticationEntryPoint entrada;

    CatalogoBearerFiltro(UsuariosAutenticacion usuarios, AuthenticationEntryPoint entrada) {
        this.usuarios = usuarios;
        this.entrada = entrada;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain cadena)
            throws ServletException, IOException {
        String autorizacion = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (autorizacion != null && autorizacion.startsWith("Bearer ")) {
            try {
                var contexto = SecurityContextHolder.createEmptyContext();
                contexto.setAuthentication(usuarios.autenticarToken(autorizacion));
                SecurityContextHolder.setContext(contexto);
            } catch (AuthenticationException ex) {
                entrada.commence(request, response, ex);
                return;
            }
        }
        cadena.doFilter(request, response);
    }
}
