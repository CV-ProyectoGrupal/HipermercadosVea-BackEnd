package com.plaza_vea.plaza.vea.geografia_tiendas.dto;

/** Zona resumida para elegir departamento, provincia o distrito. */
public record ZonaDto(
        Long id,
        String ubigeo,
        String nombre,
        String nivel,
        Long padreId) {
}
