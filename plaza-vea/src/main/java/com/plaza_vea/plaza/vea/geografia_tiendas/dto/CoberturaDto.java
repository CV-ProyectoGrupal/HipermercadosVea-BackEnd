package com.plaza_vea.plaza.vea.geografia_tiendas.dto;

import java.util.List;

import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;

/**
 * Cobertura de un distrito para un negocio: que modalidades se ofrecen
 * y que tiendas lo atienden.
 */
public record CoberturaDto(
        Long distritoId,
        Long negocioId,
        List<ModalidadEntrega> modalidades,
        List<TiendaCoberturaDto> tiendas) {
}
