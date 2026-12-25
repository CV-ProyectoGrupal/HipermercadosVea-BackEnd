package com.plaza_vea.plaza.vea.precios_promociones.dto;

import com.plaza_vea.plaza.vea.precios_promociones.entidad.MedioPago;

public record MedioPagoDto(Long id, String codigo, String nombre, String tipo) {
    public static MedioPagoDto de(MedioPago m) {
        return new MedioPagoDto(m.getId(), m.getCodigo(), m.getNombre(), m.getTipo());
    }
}
