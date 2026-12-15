package com.plaza_vea.plaza.vea;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.plaza_vea.plaza.vea.cliente.dto.DatoFacturacionDto;
import com.plaza_vea.plaza.vea.cliente.dto.DatoFacturacionEntradaDto;
import com.plaza_vea.plaza.vea.cliente.entidad.Cliente;
import com.plaza_vea.plaza.vea.cliente.entidad.DatoFacturacion;
import com.plaza_vea.plaza.vea.cliente.repositorio.ClienteRepository;
import com.plaza_vea.plaza.vea.cliente.repositorio.DatoFacturacionRepository;
import com.plaza_vea.plaza.vea.cliente.servicio.DatoFacturacionService;
import com.plaza_vea.plaza.vea.transversal.error.BusinessException;
import com.plaza_vea.plaza.vea.transversal.error.ErrorCode;

class DatoFacturacionServiceTest {

    @Test
    void crearPredeterminadoDesmarcaAnteriorYPermiteListar() {
        DatoFacturacion anterior = new DatoFacturacion();
        anterior.setId(1L);
        anterior.setClienteId(5L);
        anterior.setRuc("20100000001");
        anterior.setRazonSocial("Empresa Uno SAC");
        anterior.setEsPredeterminado(true);

        Cliente cliente = new Cliente();
        cliente.setId(5L);

        DatoFacturacionRepository datosRepo = stub(DatoFacturacionRepository.class, (m, args) -> {
            return switch (m) {
                case "findByClienteIdOrderByEsPredeterminadoDescIdAsc" -> List.of(anterior);
                case "save" -> {
                    DatoFacturacion nuevo = (DatoFacturacion) args[0];
                    nuevo.setId(2L);
                    yield nuevo;
                }
                default -> null;
            };
        });
        ClienteRepository clientesRepo = stub(ClienteRepository.class, (m, args) -> {
            if ("bloquearPorId".equals(m)) {
                return Optional.of(cliente);
            }
            return Optional.empty();
        });

        DatoFacturacionService servicio = new DatoFacturacionService(datosRepo, clientesRepo);

        DatoFacturacionDto creado = servicio.crear(5L,
                new DatoFacturacionEntradaDto("20500000002", "Empresa Dos SAC", "Av. Lima 123", true));

        assertFalse(anterior.isEsPredeterminado());
        assertTrue(creado.esPredeterminado());
        assertEquals(2L, creado.id());
        assertEquals("20500000002", creado.ruc());
        assertEquals("Empresa Dos SAC", creado.razonSocial());

        List<DatoFacturacionDto> lista = servicio.listar(5L);
        assertEquals(1, lista.size());
    }

    @Test
    void actualizarDeOtroClienteDevuelveAccesoDenegado() {
        Cliente cliente = new Cliente();
        cliente.setId(5L);

        DatoFacturacionRepository datosRepo = stub(DatoFacturacionRepository.class, (m, args) -> {
            return switch (m) {
                case "findByIdAndClienteId" -> Optional.empty();
                case "existsById" -> true;
                default -> null;
            };
        });
        ClienteRepository clientesRepo = stub(ClienteRepository.class, (m, args) -> {
            if ("bloquearPorId".equals(m)) {
                return Optional.of(cliente);
            }
            return Optional.empty();
        });

        DatoFacturacionService servicio = new DatoFacturacionService(datosRepo, clientesRepo);

        BusinessException ex = assertThrows(BusinessException.class, () ->
                servicio.actualizar(5L, 99L,
                        new DatoFacturacionEntradaDto("20500000002", "Otra SAC", null, false)));
        assertEquals(ErrorCode.ACCESO_DENEGADO, ex.getErrorCode());
    }

    @FunctionalInterface
    private interface Handler {
        Object invoke(String method, Object[] args);
    }

    @SuppressWarnings("unchecked")
    private static <T> T stub(Class<T> iface, Handler handler) {
        return (T) Proxy.newProxyInstance(
                iface.getClassLoader(),
                new Class<?>[] { iface },
                (proxy, method, args) -> handler.invoke(method.getName(), args));
    }
}
