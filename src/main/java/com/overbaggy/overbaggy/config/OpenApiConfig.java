package com.overbaggy.overbaggy.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

// S16: documentacion de la API con Swagger -> http://localhost:8080/swagger-ui.html
// Boton "Authorize": pega el token que devuelve /api/auth/login (sin la palabra Bearer).
@Configuration
@OpenAPIDefinition(
        info = @Info(title = "Overbaggy API", version = "v1", description = "API REST de la tienda Overbaggy"),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
