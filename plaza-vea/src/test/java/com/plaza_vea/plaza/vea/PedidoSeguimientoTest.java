package com.plaza_vea.plaza.vea;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;
import com.plaza_vea.plaza.vea.pedido.dto.PedidoSeguimientoDto;
import com.plaza_vea.plaza.vea.pedido.entidad.CodigoRecojo;
import com.plaza_vea.plaza.vea.pedido.entidad.EstadoEntrega;
import com.plaza_vea.plaza.vea.pedido.entidad.EstadoPedido;
import com.plaza_vea.plaza.vea.pedido.entidad.Pedido;
import com.plaza_vea.plaza.vea.pedido.entidad.PedidoGrupoEntrega;
import com.plaza_vea.plaza.vea.pedido.repositorio.CodigoRecojoRepository;
import com.plaza_vea.plaza.vea.pedido.repositorio.PedidoEstadoHistorialRepository;
import com.plaza_vea.plaza.vea.pedido.repositorio.PedidoGrupoEntregaRepository;
import com.plaza_vea.plaza.vea.pedido.repositorio.PedidoRepository;
import com.plaza_vea.plaza.vea.pedido.servicio.PedidoService;

class PedidoSeguimientoTest {

    @Test
    void seguimientoIncluyeCodigoRecojoSoloParaGruposDeRecojo() {
        Pedido pedido = new Pedido();
        pedido.setId(100L);
        pedido.setNumero("PV-20261215-0001");
        pedido.setClienteId(7L);
        pedido.setEstado(EstadoPedido.pagado);
        pedido.setCreadoEn(Instant.parse("2026-12-15T10:00:00Z"));

        PedidoGrupoEntrega grupoRecojo = grupo(1L, pedido.getId(), ModalidadEntrega.recojo);
        PedidoGrupoEntrega grupoExpress = grupo(2L, pedido.getId(), ModalidadEntrega.express);

        CodigoRecojo reciente = new CodigoRecojo();
        reciente.setId(50L);
        reciente.setGrupoId(1L);
        reciente.setCodigo("RCJ-9988");
        reciente.setGeneradoEn(Instant.parse("2026-12-15T11:00:00Z"));

        CodigoRecojo antiguo = new CodigoRecojo();
        antiguo.setId(49L);
        antiguo.setGrupoId(1L);
        antiguo.setCodigo("RCJ-1111");
        antiguo.setGeneradoEn(Instant.parse("2026-12-15T10:30:00Z"));

        PedidoRepository pedidoRepo = stub(PedidoRepository.class, (m, args) -> {
            if ("findByNumero".equals(m)) {
                return Optional.of(pedido);
            }
            return null;
        });
        PedidoGrupoEntregaRepository grupoRepo = stub(PedidoGrupoEntregaRepository.class, (m, args) -> {
            if ("findByPedidoId".equals(m)) {
                return List.of(grupoRecojo, grupoExpress);
            }
            return List.of();
        });
        PedidoEstadoHistorialRepository historialRepo = stub(PedidoEstadoHistorialRepository.class, (m, args) -> List.of());
        CodigoRecojoRepository codigoRepo = stub(CodigoRecojoRepository.class, (m, args) -> {
            if ("findByGrupoIdInOrderByGeneradoEnDesc".equals(m)) {
                return List.of(reciente, antiguo);
            }
            return List.of();
        });

        PedidoService servicio = new PedidoService(
                pedidoRepo, grupoRepo, null, null, historialRepo,
                null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null,
                null, null, codigoRepo);

        PedidoSeguimientoDto dto = servicio.seguimiento("PV-20261215-0001", 7L);

        assertEquals(2, dto.grupos().size());
        assertEquals("RCJ-9988", dto.grupos().get(0).codigoRecojo());
        assertNull(dto.grupos().get(1).codigoRecojo());
    }

    private static PedidoGrupoEntrega grupo(Long id, Long pedidoId, ModalidadEntrega modalidad) {
        PedidoGrupoEntrega g = new PedidoGrupoEntrega();
        g.setId(id);
        g.setPedidoId(pedidoId);
        g.setVendedorId(1L);
        g.setTiendaId(1L);
        g.setModalidad(modalidad);
        g.setEstado(EstadoEntrega.pendiente);
        g.setCostoEnvio(BigDecimal.ZERO);
        return g;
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
