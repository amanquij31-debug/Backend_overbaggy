package com.overbaggy.overbaggy.security;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

// Los 401/403 de las reglas por URL ocurren en el filtro de seguridad, antes de ApiExceptionHandler.
// Estos handlers los devuelven con el mismo formato { timestamp, status, mensaje }.
public final class JsonSecurityHandlers {

    private JsonSecurityHandlers() {
    }

    private static void escribir(HttpServletResponse response, HttpStatus estado, String mensaje) throws IOException {
        response.setStatus(estado.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String json = "{\"timestamp\":\"" + LocalDateTime.now() + "\",\"status\":" + estado.value()
                + ",\"mensaje\":\"" + mensaje + "\"}";
        response.getWriter().write(json);
    }

    public static AuthenticationEntryPoint noAutenticado() {
        return (request, response, ex) -> escribir(response, HttpStatus.UNAUTHORIZED,
                "Debes iniciar sesión o tu sesión expiró");
    }

    public static AccessDeniedHandler prohibido() {
        return (request, response, ex) -> escribir(response, HttpStatus.FORBIDDEN,
                "No tienes permiso para realizar esta acción");
    }
}
