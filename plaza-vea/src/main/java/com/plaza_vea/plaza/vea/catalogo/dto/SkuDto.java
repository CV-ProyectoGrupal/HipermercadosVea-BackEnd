package com.plaza_vea.plaza.vea.catalogo.dto;

import java.math.BigDecimal;
import java.util.List;

/** SKU con su precio vigente y sus imagenes. */
public record SkuDto(
        Long id,
        String codigo,
        String ean,
        String variante,
        Integer pesoG,
        Integer volumenCm3,
        boolean activo,
        List<String> imagenes,
        BigDecimal precio,
        String moneda) {
}
