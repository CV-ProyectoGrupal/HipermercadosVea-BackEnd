package com.plaza_vea.plaza.vea.cliente.servicio;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.plaza_vea.plaza.vea.cliente.entidad.Cliente;
import com.plaza_vea.plaza.vea.cliente.entidad.DireccionCliente;
import com.plaza_vea.plaza.vea.cliente.repositorio.ClienteRepository;
import com.plaza_vea.plaza.vea.cliente.repositorio.DireccionClienteRepository;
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
    private final DireccionClienteRepository direccionClienteRepository;

    public ClienteService(ClienteRepository clienteRepository,
                          DireccionClienteRepository direccionClienteRepository) {
        this.clienteRepository = clienteRepository;
        this.direccionClienteRepository = direccionClienteRepository;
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

    @Transactional
    public Cliente actualizarPerfil(Long clienteId, String nombres, String apellidos,
                                    String tipoDocumento, String numeroDocumento,
                                    String telefono, java.time.LocalDate fechaNacimiento) {
        Cliente cliente = exigir(clienteId);
        cliente.setNombres(limpiar(nombres));
        cliente.setApellidos(limpiar(apellidos));
        cliente.setTipoDocumento(limpiar(tipoDocumento));
        cliente.setNumeroDocumento(limpiar(numeroDocumento));
        cliente.setTelefono(limpiar(telefono));
        cliente.setFechaNacimiento(fechaNacimiento);
        return clienteRepository.save(cliente);
    }

    @Transactional(readOnly = true)
    public List<DireccionCliente> listarDirecciones(Long clienteId) {
        return direccionClienteRepository.findByClienteIdAndActivaTrueOrderByEsPredeterminadaDesc(clienteId);
    }

    @Transactional
    public DireccionCliente crearDireccion(Long clienteId, String alias, String direccion,
                                           String referencia, Long zonaId, boolean esPredeterminada) {
        exigir(clienteId);
        if (esPredeterminada) {
            desmarcarPredeterminadas(clienteId);
        }
        DireccionCliente nueva = new DireccionCliente();
        nueva.setClienteId(clienteId);
        nueva.setAlias(limpiar(alias));
        nueva.setDireccion(direccion.trim());
        nueva.setReferencia(limpiar(referencia));
        nueva.setZonaId(zonaId);
        nueva.setEsPredeterminada(esPredeterminada);
        nueva.setActiva(true);
        return direccionClienteRepository.save(nueva);
    }

    @Transactional
    public void eliminarDireccion(Long clienteId, Long direccionId) {
        DireccionCliente direccion = direccionClienteRepository
                .findByIdAndClienteIdAndActivaTrue(direccionId, clienteId)
                .orElseThrow(() -> new BusinessException(ErrorCode.VALIDACION, "la dirección no existe"));
        direccion.setActiva(false);
        direccion.setEsPredeterminada(false);
        direccionClienteRepository.save(direccion);
    }

    private void desmarcarPredeterminadas(Long clienteId) {
        List<DireccionCliente> direcciones = direccionClienteRepository
                .findByClienteIdAndActivaTrueOrderByEsPredeterminadaDesc(clienteId);
        for (DireccionCliente d : direcciones) {
            if (d.isEsPredeterminada()) {
                d.setEsPredeterminada(false);
                direccionClienteRepository.save(d);
            }
        }
    }

    private String limpiar(String valor) {
        if (valor == null) return null;
        String v = valor.trim();
        return v.isEmpty() ? null : v;
    }

    private Cliente crear(UUID authUserId, String email) {
        Cliente cliente = new Cliente();
        cliente.setAuthUserId(authUserId);
        cliente.setEmail(email);
        cliente.setActivo(true);
        return clienteRepository.save(cliente);
    }
}
