package com.plaza_vea.plaza.vea.transversal.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS. En desarrollo permite el front-end local (localhost:4200).
 * En produccion la propiedad llega vacia y no se registra ningun origen.
 */
@Configuration
public class CorsConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer(@Value("${app.cors.allowed-origins:}") String origenes) {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(@NonNull CorsRegistry registry) {
                List<String> permitidos = Arrays.stream(origenes.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .toList();
                if (permitidos.isEmpty()) {
                    return;
                }
                registry.addMapping("/api/**")
                        .allowedOrigins(permitidos.toArray(String[]::new))
                        .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                        .allowedHeaders("Authorization", "Content-Type", "X-Carrito-Token", "X-Cliente-Email")
                        .exposedHeaders("X-Carrito-Token")
                        .maxAge(3600);
            }
        };
    }
}
