package com.plaza_vea.plaza.vea.cliente.servicio;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.plaza_vea.plaza.vea.cliente.entidad.Cliente;
import com.plaza_vea.plaza.vea.cliente.repositorio.ClienteRepository;
import com.plaza_vea.plaza.vea.transversal.error.BusinessException;
import com.plaza_vea.plaza.vea.transversal.error.ErrorCode;

/**
 * Resolucion del cliente: lo vincula con el usuario de Supabase por
 * {@code auth_user_id}; si no existe cliente para ese usuario, lo crea a partir
 * del correo del token.
 */
@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    /** Cliente del usuario del token; lo crea si aun no existe. */
    @Transactional
    public Cliente obtenerOCrearPorAuth(UUID authUserId, String email) {
        if (authUserId == null) {
            throw new BusinessException(ErrorCode.NO_AUTENTICADO);
        }
        return clienteRepository.findByAuthUserId(authUserId)
                .orElseGet(() -> crear(authUserId, email));
    }

    /** Cliente por correo (solo perfil dev, para probar sin front-end). */
    @Transactional
    public Cliente obtenerOCrearPorEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new BusinessException(ErrorCode.VALIDACION, "el correo es obligatorio");
        }
        String limpio = email.trim();
        return clienteRepository.findByEmailIgnoreCase(limpio)
                .orElseGet(() -> crear(null, limpio));
    }

    @Transactional(readOnly = true)
    public Cliente exigir(Long clienteId) {
        return clienteRepository.findById(clienteId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CLIENTE_REQUERIDO));
    }

    private Cliente crear(UUID authUserId, String email) {
        Cliente cliente = new Cliente();
        cliente.setAuthUserId(authUserId);
        cliente.setEmail(email);
        cliente.setActivo(true);
        return clienteRepository.save(cliente);
    }
}
