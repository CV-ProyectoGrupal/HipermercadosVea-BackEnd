package com.plaza_vea.plaza.vea.precios_promociones.dto;

import java.math.BigDecimal;

import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;

/** Requisitos de la compra para acceder a la promocion. */
public record OfertaCondicionDto(
        String tipo,
        BigDecimal valorNumerico,
        Long medioPagoId,
        ModalidadEntrega modalidad) {
}
