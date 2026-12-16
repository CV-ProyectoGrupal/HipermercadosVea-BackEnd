package com.plaza_vea.plaza.vea.transversal.config;

import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

import com.plaza_vea.plaza.vea.transversal.error.ErrorCode;
import com.plaza_vea.plaza.vea.transversal.seguridad.ClienteActual;

/**
 * Seguridad de la API.
 *
 * <p>Publico: catalogo, zonas, cobertura, slots, categorias, productos, SKUs,
 * documentacion, salud y las operaciones de carrito (el anonimo se valida con
 * su token {@code X-Carrito-Token} y el identificado con el cliente actual).
 *
 * <p>Autenticacion requerida: crear pedido, ver pedidos y simular pago.
 * Se valida el JWT de Supabase contra sus JWKS y se vincula con
 * {@code cliente.auth_user_id}.
 *
 * <p>La cabecera de cliente de prueba solo permite esas rutas en dev, y solo
 * si {@code app.dev-client-header-enabled=true}. En prod la rama ni se
 * construye.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final String supabaseUrl;
    private final boolean devHeaderHabilitado;

    public SecurityConfig(@Value("${app.supabase.url:}") String supabaseUrl,
                          @Value("${spring.profiles.active:}") String perfil,
                          @Value("${app.dev-client-header-enabled:false}") boolean devDeclarado) {
        this.supabaseUrl = supabaseUrl;
        // En produccion es imposible, aunque la propiedad diga true.
        this.devHeaderHabilitado = !"prod".equals(perfil) && devDeclarado;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Documentacion y salud.
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**",
                                "/v3/api-docs/**", "/api/salud")
                        .permitAll()
                        // Geografia y catalogo.
                        .requestMatchers(HttpMethod.GET,
                                "/api/zonas/**", "/api/cobertura/**", "/api/categorias/**",
                                "/api/productos/**", "/api/skus/**", "/api/slots/**")
                        .permitAll()
                        // Carrito: el anonimo se valida con su token en el servicio.
                        .requestMatchers("/api/carritos/**")
                        .permitAll()
                        // Pedidos y pago: autenticados. En dev con la cabecera de
                        // prueba habilitada, la autenticacion la resuelve el servicio.
                        .requestMatchers("/api/pedidos/**", "/api/clientes/**")
                        .access((contextoSeguridad, exchange) -> {
                            // En dev con la cabecera de prueba habilitada, la
                            // autenticacion la resuelve el servicio.
                            var autenticacion = org.springframework.security.core.context
                                    .SecurityContextHolder.getContext().getAuthentication();
                            boolean autenticado = autenticacion != null
                                    && autenticacion.isAuthenticated();
                            boolean abierto = devHeaderHabilitado || autenticado;
                            return new org.springframework.security.authorization
                                    .AuthorizationDecision(abierto);
                        })
                        .anyRequest().permitAll())
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(puntoDeEntrada())
                        .accessDeniedHandler(denegado()))
                .oauth2ResourceServer(o -> o
                        .authenticationEntryPoint(puntoDeEntrada())
                        .jwt(jwt -> {
                            if (supabaseUrl != null && !supabaseUrl.isBlank()) {
                                jwt.jwkSetUri(supabaseUrl.replaceAll("/$", "")
                                        + "/auth/v1/.well-known/jwks.json");
                            }
                        }));

        return http.build();
    }

    /** 401 con el formato de error del API. */
    private AuthenticationEntryPoint puntoDeEntrada() {
        return (request, response, authException) -> escribirError(response, 401,
                ErrorCode.NO_AUTENTICADO);
    }

    /** 403 con el formato de error del API. */
    private AccessDeniedHandler denegado() {
        return (request, response, accessDeniedException) -> escribirError(response, 403,
                ErrorCode.ACCESO_DENEGADO);
    }

    /**
     * Escribe la respuesta de error con el mismo formato del manejador global.
     *
     * <p>Se arma a mano: en Spring Boot 4 el ObjectMapper de Jackson 2 ya no se
     * autoconfigura, y estos campos son fijos y sin caracteres especiales
     * (el codigo viene del enum y el mensaje esta escrito aqui).
     */
    private void escribirError(jakarta.servlet.http.HttpServletResponse response,
                               int status, ErrorCode codigo) throws java.io.IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String json = "{\"codigo\":\"" + codigo.getCode()
                + "\",\"mensaje\":\"" + codigo.getMessage()
                + "\",\"timestamp\":\"" + java.time.Instant.now()
                + "\",\"detalle\":null,\"camposInvalidos\":null}";
        response.getWriter().write(json);
    }
}
