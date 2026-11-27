package com.plaza_vea.plaza.vea.catalogo.dto;

import java.math.BigDecimal;

/** Promocion automatica visible en la ficha del producto. */
public record PromocionVisibleDto(
        Long id,
        String codigo,
        String nombre,
        String tipo,
        BigDecimal valor,
        String descripcion) {
}
