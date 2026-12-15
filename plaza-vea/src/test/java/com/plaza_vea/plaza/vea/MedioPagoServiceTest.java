package com.plaza_vea.plaza.vea;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.plaza_vea.plaza.vea.organizacion.repositorio.NegocioRepository;
import com.plaza_vea.plaza.vea.precios_promociones.dto.MedioPagoDto;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.MedioPago;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.PlanCuotas;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.MedioPagoRepository;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.PlanCuotasRepository;
import com.plaza_vea.plaza.vea.precios_promociones.servicio.MedioPagoService;
import com.plaza_vea.plaza.vea.transversal.error.BusinessException;

class MedioPagoServiceTest {

    @Test
    void listaMediosConSusPlanesDeCuotas() {
        MedioPago tarjeta = medioPago(1L, "VISA", "Tarjeta Visa", "tarjeta_credito");
        MedioPago yape = medioPago(2L, "YAPE", "Yape", "app");

        PlanCuotas tresCuotas = plan(10L, 1L, (short) 3, new BigDecimal("0.00"), new BigDecimal("100.00"));
        PlanCuotas seisCuotas = plan(11L, 1L, (short) 6, new BigDecimal("0.025"), new BigDecimal("300.00"));

        MedioPagoRepository medioRepo = stub(MedioPagoRepository.class, (m, args) -> {
            if ("findByActivoTrueOrderByIdAsc".equals(m)) {
                return List.of(tarjeta, yape);
            }
            return List.of();
        });
        PlanCuotasRepository planRepo = stub(PlanCuotasRepository.class, (m, args) -> {
            if ("findByMedioPagoIdInAndActivoTrueOrderByNumeroCuotasAsc".equals(m)) {
                return List.of(tresCuotas, seisCuotas);
            }
            return List.of();
        });
        NegocioRepository negocioRepo = stub(NegocioRepository.class, (m, args) -> {
            if ("existsById".equals(m)) {
                return Long.valueOf(1L).equals(args[0]);
            }
            return false;
        });

        MedioPagoService servicio = new MedioPagoService(medioRepo, planRepo, negocioRepo);

        List<MedioPagoDto> resultado = servicio.listar(1L);

        assertEquals(2, resultado.size());
        assertEquals(2, resultado.get(0).planes().size());
        assertEquals((short) 3, resultado.get(0).planes().get(0).numeroCuotas());
        assertEquals(new BigDecimal("0.025"), resultado.get(0).planes().get(1).tasaMensual());
        assertEquals(new BigDecimal("300.00"), resultado.get(0).planes().get(1).montoMinimo());
        assertTrue(resultado.get(1).planes().isEmpty());

        assertThrows(BusinessException.class, () -> servicio.listar(999L));
    }

    private static MedioPago medioPago(Long id, String codigo, String nombre, String tipo) {
        MedioPago m = new MedioPago();
        m.setId(id);
        m.setCodigo(codigo);
        m.setNombre(nombre);
        m.setTipo(tipo);
        m.setActivo(true);
        return m;
    }

    private static PlanCuotas plan(Long id, Long medioId, short cuotas, BigDecimal tasa, BigDecimal min) {
        PlanCuotas p = new PlanCuotas();
        p.setId(id);
        p.setMedioPagoId(medioId);
        p.setNumeroCuotas(cuotas);
        p.setTasaMensual(tasa);
        p.setMontoMinimo(min);
        p.setActivo(true);
        return p;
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
