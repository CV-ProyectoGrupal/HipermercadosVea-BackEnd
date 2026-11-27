package com.plaza_vea.plaza.vea.transversal.seguridad;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.plaza_vea.plaza.vea.cliente.entidad.Cliente;
import com.plaza_vea.plaza.vea.cliente.servicio.ClienteService;
import com.plaza_vea.plaza.vea.transversal.error.BusinessException;
import com.plaza_vea.plaza.vea.transversal.error.ErrorCode;

/**
 * Resuelve el cliente de la peticion actual, sin que el controlador tenga que
 * manipular cabeceras.
 *
 * <p>Dos caminos:
 * <ol>
 *   <li>Token de Supabase autenticado: el filtro de seguridad deja el sub y el
 *       correo como atributos de la peticion. Se vincula con
 *       {@code auth_user_id} y, si no existe cliente, se crea con el correo.</li>
 *   <li>Solo perfil dev y <b>desactivado por defecto</b>: la cabecera
 *       {@code X-Cliente-Email} fija el cliente por correo para probar sin
 *       front-end.</li>
 * </ol>
 *
 * <p>En produccion el perfil {@code prod} fija el flag a false aunque se
 * declare la propiedad, asi que es imposible activarlo ahi.
 */
@Component
public class ClienteActual {

    /** Cabecera de prueba. Solo tiene efecto en dev y si se habilita. */
    public static final String CABECERA_DEV = "X-Cliente-Email";

    private final ClienteService clienteService;
    private final boolean devHabilitado;

    public ClienteActual(ClienteService clienteService,
                         @Value("${spring.profiles.active:}") String perfil,
                         @Value("${app.dev-client-header-enabled:false}") boolean devDeclarado) {
        this.clienteService = clienteService;
        // En prod nunca, aunque la propiedad diga true.
        this.devHabilitado = !"prod".equals(perfil) && devDeclarado;
    }

    public boolean devActivo() {
        return devHabilitado;
    }

    /** Cliente de la peticion actual. Sin token y sin cabecera -> NO_AUTENTICADO. */
    public Cliente actual() {
        Jwt jwt = jwtActual();
        if (jwt != null) {
            return clienteService.obtenerOCrearPorAuth(
                    UUID.fromString(jwt.getSubject()), jwt.getClaimAsString("email"));
        }
        if (devHabilitado) {
            String emailDev = cabecera(CABECERA_DEV);
            if (emailDev != null && !emailDev.isBlank()) {
                return clienteService.obtenerOCrearPorEmail(emailDev);
            }
        }
        throw new BusinessException(ErrorCode.NO_AUTENTICADO);
    }

    /** Cliente si la peticion esta autenticada; null si no lo esta. */
    public Long idOPcional() {
        try {
            return actual().getId();
        } catch (BusinessException e) {
            return null;
        }
    }

    /** Id del cliente de la peticion actual. */
    public Long idActual() {
        return actual().getId();
    }

    /** JWT de Supabase de la peticion, o null si no hay. */
    private Jwt jwtActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }
        return auth.getPrincipal() instanceof Jwt jwt ? jwt : null;
    }

    private String cabecera(String nombre) {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        if (!(attrs instanceof ServletRequestAttributes servletAttrs)) {
            return null;
        }
        return servletAttrs.getRequest().getHeader(nombre);
    }

    @SuppressWarnings("unchecked")
    private <T> T atributo(String nombre, Class<T> tipo) {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return null;
        }
        Object valor = attrs.getAttribute(nombre, RequestAttributes.SCOPE_REQUEST);
        return tipo.isInstance(valor) ? (T) valor : null;
    }
}
