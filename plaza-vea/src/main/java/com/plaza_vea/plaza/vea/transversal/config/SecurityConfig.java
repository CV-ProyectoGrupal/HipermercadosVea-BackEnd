package com.plaza_vea.plaza.vea.transversal.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Seguridad.
 *
 * <p>NOTA DE BLOQUE: mientras se construyen catalogo, carrito, stock y pedido, la cadena
 * deja pasar todo lo que este bajo {@code /api/**} y la documentacion, para poder probar
 * cada bloque por separado. El bloque de seguridad sustituye este {@code anyRequest} por
 * la regla final (publico vs. Bearer Supabase vs. cabecera de cliente de solo-dev).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/api/salud",
                                "/api/**")
                        .permitAll()
                        .anyRequest().permitAll());
        return http.build();
    }
}
