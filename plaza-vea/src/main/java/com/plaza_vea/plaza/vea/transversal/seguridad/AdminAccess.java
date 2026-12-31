package com.plaza_vea.plaza.vea.transversal.seguridad;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.plaza_vea.plaza.vea.cliente.entidad.Cliente;
import com.plaza_vea.plaza.vea.transversal.error.BusinessException;
import com.plaza_vea.plaza.vea.transversal.error.ErrorCode;

/**
 * Control de acceso simple para endpoints administrativos.
 *
 * <p>Regla: se permite si app.admin-open=true (útil en dev) o si el email del
 * usuario autenticado está en app.admin-emails (lista separada por comas).
 * Si no hay emails configurados y admin-open=false, se deniega.
 */
@Component
public class AdminAccess {

    private final ClienteActual clienteActual;
    private final boolean adminOpen;
    private final Set<String> adminEmails;

    public AdminAccess(ClienteActual clienteActual,
                       @Value("${app.admin-open:true}") boolean adminOpen,
                       @Value("${app.admin-emails:}") String adminEmails) {
        this.clienteActual = clienteActual;
        this.adminOpen = adminOpen;
        this.adminEmails = Arrays.stream(adminEmails.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }

    /** Exige que el usuario actual sea admin; devuelve el cliente autenticado. */
    public Cliente exigirAdmin() {
        Cliente cliente = clienteActual.actual();
        if (adminOpen) {
            return cliente;
        }
        String email = cliente.getEmail() == null ? "" : cliente.getEmail().trim().toLowerCase();
        if (!adminEmails.isEmpty() && adminEmails.contains(email)) {
            return cliente;
        }
        throw new BusinessException(ErrorCode.ACCESO_DENEGADO,
                "se requiere rol administrador para esta operación");
    }
}
