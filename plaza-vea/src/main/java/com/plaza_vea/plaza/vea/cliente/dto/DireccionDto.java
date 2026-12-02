package com.plaza_vea.plaza.vea.cliente.dto;

import com.plaza_vea.plaza.vea.cliente.entidad.DireccionCliente;

/** Datos de direccion que devuelve la API. */
public record DireccionDto(Long id, String alias, String direccion, String referencia,
                           Long zonaId, boolean esPredeterminada) {
    public static DireccionDto de(DireccionCliente direccion) {
        return new DireccionDto(direccion.getId(), direccion.getAlias(), direccion.getDireccion(),
                direccion.getReferencia(), direccion.getZonaId(), direccion.isEsPredeterminada());
    }
}
