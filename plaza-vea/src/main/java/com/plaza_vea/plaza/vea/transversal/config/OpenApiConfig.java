package com.plaza_vea.plaza.vea.transversal.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

/**
 * Documentacion OpenAPI. Solo se registra en el perfil dev: en prod
 * {@code springdoc.api-docs.enabled=false} la apaga por completo.
 */
@Configuration
@Profile("dev")
public class OpenApiConfig {

    public static final String ESQUEMA_BEARER = "bearerSupabase";
    public static final String ESQUEMA_TOKEN_ANONIMO = "tokenCarritoAnonimo";

    @Bean
    public OpenAPI plazaVeaOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Plaza Vea - Supermercado y Electrohogar")
                        .description("""
                                API de la replica de supermercado y electrohogar.

                                ## Autenticacion
                                * **Publico**: catalogo, zonas, cobertura, slots, documentacion,
                                  salud y operaciones de carrito anonimo (cabecera `X-Carrito-Token`).
                                * **Bearer Supabase**: crear pedido, consultar pedidos, simular pago
                                  y carritos de usuario identificado.

                                ## Cabecera de prueba (solo dev)
                                `X-Cliente-Email` fija el cliente por correo para probar sin
                                front-end. Solo existe en el perfil `dev` y esta desactivada
                                por defecto; es imposible activarla en `prod`.
                                """)
                        .version("1.0.0")
                        .contact(new Contact().name("Plaza Vea API")))
                .components(new Components()
                        .addSecuritySchemes(ESQUEMA_BEARER, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT de Supabase (Authorization: Bearer <token>)"))
                        .addSecuritySchemes(ESQUEMA_TOKEN_ANONIMO, new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name("X-Carrito-Token")
                                .description("Token UUID de carrito anonimo")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_BEARER));
    }
}
