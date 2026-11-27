package com.plaza_vea.plaza.vea.carrito.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;

/** Vista del carrito con sus lineas (sin precios: eso lo da la cotizacion). */
public record CarritoDto(
        Long id,
        UUID tokenAnonimo,
        Long negocioId,
        Long distritoId,
        Long tiendaId,
        ModalidadEntrega modalidad,
        String estado,
        List<LineaDto> lineas,
        List<String> cupones,
        int unidadesTotales) {

    public record LineaDto(
            Long id,
            Long skuId,
            String codigo,
            String nombre,
            int cantidad,
            Long vendedorId) {
    }
}
