package com.uah.peliculas_backend.seguridad;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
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
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.function.Consumer;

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
        return autenticar("/api/usuarios/sesion", headers -> headers.setBasicAuth(
                solicitud.getName(), solicitud.getCredentials().toString(), StandardCharsets.UTF_8));
    }

    Authentication autenticarToken(String autorizacion) {
        return autenticar("/api/usuarios/sesion/catalogo",
                headers -> headers.set(HttpHeaders.AUTHORIZATION, autorizacion));
    }

    private Authentication autenticar(String ruta, Consumer<HttpHeaders> cabeceras) {
        Sesion sesion;
        try {
            sesion = usuarios.get().uri(ruta).headers(cabeceras)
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
