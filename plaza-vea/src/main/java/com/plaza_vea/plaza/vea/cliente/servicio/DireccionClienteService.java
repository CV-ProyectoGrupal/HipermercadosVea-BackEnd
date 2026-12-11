package com.plaza_vea.plaza.vea.cliente.servicio;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.plaza_vea.plaza.vea.cliente.dto.DireccionDto;
import com.plaza_vea.plaza.vea.cliente.dto.DireccionEntradaDto;
import com.plaza_vea.plaza.vea.cliente.entidad.DireccionCliente;
import com.plaza_vea.plaza.vea.cliente.repositorio.ClienteRepository;
import com.plaza_vea.plaza.vea.cliente.repositorio.DireccionClienteRepository;
import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.Zona;
import com.plaza_vea.plaza.vea.geografia_tiendas.repositorio.ZonaRepository;
import com.plaza_vea.plaza.vea.transversal.error.BusinessException;
import com.plaza_vea.plaza.vea.transversal.error.ErrorCode;

@Service
public class DireccionClienteService {
    private final DireccionClienteRepository direcciones;
    private final ClienteRepository clientes;
    private final ZonaRepository zonas;

    public DireccionClienteService(DireccionClienteRepository direcciones,
                                   ClienteRepository clientes, ZonaRepository zonas) {
        this.direcciones = direcciones;
        this.clientes = clientes;
        this.zonas = zonas;
    }

    /** Lista solo las direcciones activas del cliente. */
    @Transactional(readOnly = true)
    public List<DireccionDto> listar(Long clienteId) {
        return direcciones.findByClienteIdAndActivaTrueOrderByEsPredeterminadaDesc(clienteId)
                .stream().map(DireccionDto::de).toList();
    }

    @Transactional
    public DireccionDto crear(Long clienteId, DireccionEntradaDto entrada) {
        zonas.findByIdAndNivel(entrada.zonaId(), Zona.NIVEL_DISTRITO)
                .orElseThrow(() -> new BusinessException(ErrorCode.VALIDACION,
                        "la zona indicada no es un distrito"));
        // Evita que dos solicitudes asignen predeterminadas al mismo tiempo.
        clientes.bloquearPorId(clienteId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CLIENTE_REQUERIDO));
        // La nueva predeterminada reemplaza a la anterior.
        if (entrada.esPredeterminada()) {
            direcciones.findByClienteIdAndActivaTrueOrderByEsPredeterminadaDesc(clienteId)
                    .forEach(d -> d.setEsPredeterminada(false));
            direcciones.flush();
        }
        DireccionCliente direccion = new DireccionCliente();
        direccion.setClienteId(clienteId);
        direccion.setZonaId(entrada.zonaId());
        direccion.setAlias(entrada.alias());
        direccion.setDireccion(entrada.direccion().trim());
        direccion.setReferencia(entrada.referencia());
        direccion.setEsPredeterminada(entrada.esPredeterminada());
        return DireccionDto.de(direcciones.save(direccion));
    }

    @Transactional
    public DireccionDto actualizar(Long clienteId, Long id, DireccionEntradaDto entrada) {
        clientes.bloquearPorId(clienteId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CLIENTE_REQUERIDO));
        DireccionCliente direccion = exigirDireccionPropia(clienteId, id);
        zonas.findByIdAndNivel(entrada.zonaId(), Zona.NIVEL_DISTRITO)
                .orElseThrow(() -> new BusinessException(ErrorCode.VALIDACION,
                        "la zona indicada no es un distrito"));
        if (entrada.esPredeterminada()) {
            direcciones.findByClienteIdAndActivaTrueOrderByEsPredeterminadaDesc(clienteId)
                    .forEach(d -> d.setEsPredeterminada(false));
            direcciones.flush();
        }
        direccion.setZonaId(entrada.zonaId());
        direccion.setAlias(entrada.alias());
        direccion.setDireccion(entrada.direccion().trim());
        direccion.setReferencia(entrada.referencia());
        direccion.setEsPredeterminada(entrada.esPredeterminada());
        return DireccionDto.de(direccion);
    }

    /** Desactiva una direccion activa que pertenece al cliente. */
    @Transactional
    public void desactivar(Long clienteId, Long id) {
        DireccionCliente direccion = exigirDireccionPropia(clienteId, id);
        direccion.setActiva(false);
        direccion.setEsPredeterminada(false);
    }

    private DireccionCliente exigirDireccionPropia(Long clienteId, Long id) {
        return direcciones.findByIdAndClienteIdAndActivaTrue(id, clienteId)
                .orElseThrow(() -> new BusinessException(direcciones.existsByIdAndActivaTrue(id)
                        ? ErrorCode.ACCESO_DENEGADO : ErrorCode.RECURSO_NO_ENCONTRADO));
    }
}
