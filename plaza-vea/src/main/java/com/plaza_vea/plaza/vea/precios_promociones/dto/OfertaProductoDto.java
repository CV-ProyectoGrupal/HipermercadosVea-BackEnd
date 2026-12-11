package com.plaza_vea.plaza.vea.precios_promociones.dto;

import java.math.BigDecimal;

/** Producto y variante alcanzados, con precios unitarios de referencia. */
public record OfertaProductoDto(
        Long productoId,
        Long skuId,
        String nombre,
        String slug,
        String codigoSku,
        String moneda,
        BigDecimal precioLista,
        BigDecimal precioOferta) {
}
