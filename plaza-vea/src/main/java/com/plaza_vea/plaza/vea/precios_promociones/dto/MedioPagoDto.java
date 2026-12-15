package com.plaza_vea.plaza.vea.precios_promociones.dto;

import java.math.BigDecimal;
import java.util.List;

import com.plaza_vea.plaza.vea.precios_promociones.entidad.MedioPago;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.PlanCuotas;

/** Medio de pago activo con sus planes de cuotas vigentes. */
public record MedioPagoDto(
        Long id,
        String codigo,
        String nombre,
        String tipo,
        List<PlanCuotasDto> planes) {

    public static MedioPagoDto de(MedioPago medioPago, List<PlanCuotas> planes) {
        return new MedioPagoDto(
                medioPago.getId(),
                medioPago.getCodigo(),
                medioPago.getNombre(),
                medioPago.getTipo(),
                planes.stream().map(PlanCuotasDto::de).toList());
    }

    public record PlanCuotasDto(
            Long id,
            short numeroCuotas,
            BigDecimal tasaMensual,
            BigDecimal montoMinimo) {

        public static PlanCuotasDto de(PlanCuotas plan) {
            return new PlanCuotasDto(
                    plan.getId(),
                    plan.getNumeroCuotas(),
                    plan.getTasaMensual(),
                    plan.getMontoMinimo());
        }
    }
}
