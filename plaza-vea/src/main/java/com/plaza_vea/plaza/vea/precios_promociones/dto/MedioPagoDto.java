package com.plaza_vea.plaza.vea.precios_promociones.dto;

import com.plaza_vea.plaza.vea.precios_promociones.entidad.MedioPago;

/** Medio de pago activo disponible en el checkout. */
public record MedioPagoDto(Long id, String codigo, String nombre, String tipo) {

    public static MedioPagoDto de(MedioPago medio) {
        return new MedioPagoDto(medio.getId(), medio.getCodigo(), medio.getNombre(),
                medio.getTipo());
    }
}
