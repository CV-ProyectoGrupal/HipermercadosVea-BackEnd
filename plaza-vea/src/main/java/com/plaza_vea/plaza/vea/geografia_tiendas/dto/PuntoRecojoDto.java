package com.plaza_vea.plaza.vea.geografia_tiendas.dto;

import java.math.BigDecimal;

public record PuntoRecojoDto(
        Long id,
        Long tiendaId,
        String nombre,
        String direccion,
        BigDecimal latitud,
        BigDecimal longitud,
        boolean activo) {
}
