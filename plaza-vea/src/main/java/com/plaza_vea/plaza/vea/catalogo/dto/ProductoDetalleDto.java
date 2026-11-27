package com.plaza_vea.plaza.vea.catalogo.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** Ficha completa del producto por slug. */
public record ProductoDetalleDto(
        Long id,
        String nombre,
        String slug,
        String descripcion,
        String infoInteres,
        Long categoriaId,
        String categoria,
        Long marcaId,
        String marca,
        Long vendedorId,
        String vendedor,
        Map<String, Object> atributos,
        List<SkuDto> skus,
        PromocionVisibleDto promocion,
        DisponibilidadDto disponibilidad) {
}
