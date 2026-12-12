package com.uah.peliculas_backend.seguridad;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class CatalogoCsrfControlador {
    @GetMapping("/api/catalogo/csrf")
    CsrfToken token(CsrfToken token) {
        return token;
    }
}
