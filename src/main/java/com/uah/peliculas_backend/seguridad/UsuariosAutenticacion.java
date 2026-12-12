package com.uah.peliculas_backend.seguridad;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;

@Component
class UsuariosAutenticacion implements AuthenticationProvider {
    private final RestClient usuarios;

    UsuariosAutenticacion(@Value("${usuarios.base-url}") String baseUrl) {
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
        JdkClientHttpRequestFactory peticiones = new JdkClientHttpRequestFactory(http);
        peticiones.setReadTimeout(Duration.ofSeconds(3));
        usuarios = RestClient.builder().baseUrl(baseUrl).requestFactory(peticiones).build();
    }

    @Override
    public Authentication authenticate(Authentication solicitud) {
        Sesion sesion;
        try {
            sesion = usuarios.get().uri("/api/usuarios/sesion")
                    .headers(headers -> headers.setBasicAuth(
                            solicitud.getName(), solicitud.getCredentials().toString()))
                    .retrieve().body(Sesion.class);
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 401) {
                throw new BadCredentialsException("Credenciales inválidas");
            }
            throw new AuthenticationServiceException("Servicio de usuarios no disponible", ex);
        } catch (RestClientException ex) {
            throw new AuthenticationServiceException("Servicio de usuarios no disponible", ex);
        }

        if (sesion == null || sesion.username() == null || sesion.roles() == null) {
            throw new AuthenticationServiceException("Respuesta inválida del servicio de usuarios");
        }
        if (!sesion.enabled()) {
            throw new BadCredentialsException("Cuenta desactivada");
        }
        return UsernamePasswordAuthenticationToken.authenticated(sesion.username(), null,
                AuthorityUtils.createAuthorityList(sesion.roles()));
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }

    private record Sesion(String username, boolean enabled, List<String> roles) {}
}
