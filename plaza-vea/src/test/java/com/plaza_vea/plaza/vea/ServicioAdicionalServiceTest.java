package com.plaza_vea.plaza.vea;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.plaza_vea.plaza.vea.catalogo.dto.ServicioAdicionalDto;
import com.plaza_vea.plaza.vea.catalogo.entidad.ServicioAdicional;
import com.plaza_vea.plaza.vea.catalogo.entidad.Sku;
import com.plaza_vea.plaza.vea.catalogo.entidad.SkuServicio;
import com.plaza_vea.plaza.vea.catalogo.repositorio.ServicioAdicionalRepository;
import com.plaza_vea.plaza.vea.catalogo.repositorio.SkuRepository;
import com.plaza_vea.plaza.vea.catalogo.repositorio.SkuServicioRepository;
import com.plaza_vea.plaza.vea.catalogo.servicio.ServicioAdicionalService;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.PrecioBase;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.PrecioBaseRepository;
import com.plaza_vea.plaza.vea.transversal.error.BusinessException;
import com.plaza_vea.plaza.vea.transversal.error.ErrorCode;

class ServicioAdicionalServiceTest {

    @Test
    void listaServiciosConPrecioCalculado() {
        Sku sku = new Sku();
        sku.setId(10L);
        sku.setActivo(true);

        SkuServicio enlace = new SkuServicio();
        enlace.setSkuId(10L);
        enlace.setServicioId(1L);

        ServicioAdicional garantia = new ServicioAdicional();
        garantia.setId(1L);
        garantia.setNombre("Garantia Extendida 12M");
        garantia.setTipo("garantia");
        garantia.setPorcentajeSobrePrecio(new BigDecimal("10.00"));
        garantia.setMesesVigencia(12);
        garantia.setActivo(true);

        PrecioBase pb = new PrecioBase();
        pb.setPrecio(new BigDecimal("1000.00"));

        SkuRepository skuRepo = stub(SkuRepository.class, (m, args) -> {
            if ("findById".equals(m) && Long.valueOf(10L).equals(args[0])) {
                return Optional.of(sku);
            }
            return Optional.empty();
        });
        SkuServicioRepository skuServRepo = stub(SkuServicioRepository.class, (m, args) -> {
            if ("findBySkuId".equals(m)) {
                return List.of(enlace);
            }
            return List.of();
        });
        ServicioAdicionalRepository servRepo = stub(ServicioAdicionalRepository.class, (m, args) -> {
            if ("findByIdInAndActivoTrueOrderByIdAsc".equals(m)) {
                return List.of(garantia);
            }
            return List.of();
        });
        PrecioBaseRepository precioRepo = stub(PrecioBaseRepository.class, (m, args) -> {
            if ("vigentesDeSku".equals(m)) {
                return List.of(pb);
            }
            return List.of();
        });

        ServicioAdicionalService servicio = new ServicioAdicionalService(
                skuRepo, skuServRepo, servRepo, precioRepo);

        List<ServicioAdicionalDto> resultado = servicio.listarPorSku(10L, 1L);

        assertEquals(1, resultado.size());
        assertEquals("Garantia Extendida 12M", resultado.get(0).nombre());
        assertEquals(new BigDecimal("100.00"), resultado.get(0).precio());
        assertEquals(12, resultado.get(0).mesesVigencia());
    }

    @Test
    void skuSinServiciosDevuelveListaVaciaYSkuInexistenteFalla() {
        Sku sku = new Sku();
        sku.setId(20L);
        sku.setActivo(true);

        SkuRepository skuRepo = stub(SkuRepository.class, (m, args) -> {
            if ("findById".equals(m) && Long.valueOf(20L).equals(args[0])) {
                return Optional.of(sku);
            }
            return Optional.empty();
        });
        SkuServicioRepository skuServRepo = stub(SkuServicioRepository.class, (m, args) -> List.of());

        ServicioAdicionalService servicio = new ServicioAdicionalService(
                skuRepo, skuServRepo, null, null);

        assertTrue(servicio.listarPorSku(20L, null).isEmpty());

        BusinessException ex = assertThrows(BusinessException.class, () -> servicio.listarPorSku(999L, null));
        assertEquals(ErrorCode.SKU_NO_ENCONTRADO, ex.getErrorCode());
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
