package com.plaza_vea.plaza.vea.cliente.dto;

import com.plaza_vea.plaza.vea.cliente.entidad.DireccionCliente;

public record DireccionClienteDto(
        Long id,
        String alias,
        String direccion,
        String referencia,
        Long zonaId,
        boolean esPredeterminada) {

    public static DireccionClienteDto de(DireccionCliente d) {
        return new DireccionClienteDto(
                d.getId(),
                d.getAlias(),
                d.getDireccion(),
                d.getReferencia(),
                d.getZonaId(),
                d.isEsPredeterminada());
    }
}
