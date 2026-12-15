package com.plaza_vea.plaza.vea.cliente.servicio;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.plaza_vea.plaza.vea.cliente.dto.DatoFacturacionDto;
import com.plaza_vea.plaza.vea.cliente.dto.DatoFacturacionEntradaDto;
import com.plaza_vea.plaza.vea.cliente.entidad.DatoFacturacion;
import com.plaza_vea.plaza.vea.cliente.repositorio.ClienteRepository;
import com.plaza_vea.plaza.vea.cliente.repositorio.DatoFacturacionRepository;
import com.plaza_vea.plaza.vea.transversal.error.BusinessException;
import com.plaza_vea.plaza.vea.transversal.error.ErrorCode;

/** Gestiona los datos de facturacion del cliente autenticado. */
@Service
public class DatoFacturacionService {

    private final DatoFacturacionRepository datos;
    private final ClienteRepository clientes;

    public DatoFacturacionService(DatoFacturacionRepository datos, ClienteRepository clientes) {
        this.datos = datos;
        this.clientes = clientes;
    }

    @Transactional(readOnly = true)
    public List<DatoFacturacionDto> listar(Long clienteId) {
        if (clienteId == null) {
            throw new BusinessException(ErrorCode.CLIENTE_REQUERIDO);
        }
        return datos.findByClienteIdOrderByEsPredeterminadoDescIdAsc(clienteId)
                .stream()
                .map(DatoFacturacionDto::de)
                .toList();
    }

    @Transactional
    public DatoFacturacionDto crear(Long clienteId, DatoFacturacionEntradaDto entrada) {
        bloquearCliente(clienteId);
        if (entrada.esPredeterminado()) {
            desmarcarPredeterminado(clienteId);
        }
        DatoFacturacion dato = new DatoFacturacion();
        dato.setClienteId(clienteId);
        asignarCampos(dato, entrada);
        return DatoFacturacionDto.de(datos.save(dato));
    }

    @Transactional
    public DatoFacturacionDto actualizar(Long clienteId, Long id, DatoFacturacionEntradaDto entrada) {
        bloquearCliente(clienteId);
        DatoFacturacion dato = datos.findByIdAndClienteId(id, clienteId)
                .orElseThrow(() -> new BusinessException(datos.existsById(id)
                        ? ErrorCode.ACCESO_DENEGADO : ErrorCode.RECURSO_NO_ENCONTRADO));
        if (entrada.esPredeterminado()) {
            desmarcarPredeterminado(clienteId);
        }
        asignarCampos(dato, entrada);
        return DatoFacturacionDto.de(dato);
    }

    private void bloquearCliente(Long clienteId) {
        if (clienteId == null) {
            throw new BusinessException(ErrorCode.CLIENTE_REQUERIDO);
        }
        clientes.bloquearPorId(clienteId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CLIENTE_REQUERIDO));
    }

    private void desmarcarPredeterminado(Long clienteId) {
        datos.findByClienteIdOrderByEsPredeterminadoDescIdAsc(clienteId)
                .forEach(d -> d.setEsPredeterminado(false));
        datos.flush();
    }

    private static void asignarCampos(DatoFacturacion dato, DatoFacturacionEntradaDto entrada) {
        dato.setRuc(entrada.ruc().trim());
        dato.setRazonSocial(entrada.razonSocial().trim());
        dato.setDireccionFiscal(entrada.direccionFiscal() == null || entrada.direccionFiscal().isBlank()
                ? null : entrada.direccionFiscal().trim());
        dato.setEsPredeterminado(entrada.esPredeterminado());
    }
}
