package com.plaza_vea.plaza.vea.catalogo.dto;

import java.math.BigDecimal;

/**
 * Producto del listado: su precio vigente y si hay stock en la tienda que
 * atiende el distrito indicado.
 */
public record ProductoListadoDto(
        Long id,
        String nombre,
        String slug,
        Long categoriaId,
        Long marcaId,
        String marca,
        Long vendedorId,
        String imagenPrincipal,
        BigDecimal precio,
        String moneda,
        boolean hayStock) {
}
