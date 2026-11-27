package com.plaza_vea.plaza.vea.catalogo.dto;

import java.util.List;

import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;

/** Disponibilidad del producto en la tienda que atiende un distrito. */
public record DisponibilidadDto(
        Long distritoId,
        Long tiendaId,
        String tienda,
        int stockDisponible,
        boolean hayStock,
        List<ModalidadEntrega> modalidadesPermitidas) {
}
