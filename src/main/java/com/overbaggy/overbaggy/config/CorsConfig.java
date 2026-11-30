package com.overbaggy.overbaggy.config;

import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

// S16: CORS. Permite que el navegador deje a Angular (otro origen) llamar a esta API.
// Origenes: propiedad app.cors.origins (variable APP_CORS_ORIGINS), separados por coma.
@Configuration
public class CorsConfig {

    @Value("${app.cors.origins}")
    private String origenes;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        List<String> permitidos = Arrays.stream(origenes.split(",")).map(String::trim).filter(o -> !o.isEmpty()).toList();
        CorsConfiguration configuracion = new CorsConfiguration();
        configuracion.setAllowedOrigins(permitidos);
        configuracion.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuracion.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/**", configuracion);
        return fuente;
    }
}
