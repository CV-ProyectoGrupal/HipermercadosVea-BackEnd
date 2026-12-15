package com.plaza_vea.plaza.vea.catalogo.dto;

import java.math.BigDecimal;

import com.plaza_vea.plaza.vea.catalogo.entidad.ServicioAdicional;

/** Servicio adicional disponible para un SKU (garantia o instalacion). */
public record ServicioAdicionalDto(
        Long id,
        String nombre,
        String tipo,
        BigDecimal porcentajeSobrePrecio,
        BigDecimal precio,
        Integer mesesVigencia) {

    public static ServicioAdicionalDto de(ServicioAdicional servicio, BigDecimal precioCalculado) {
        return new ServicioAdicionalDto(
                servicio.getId(),
                servicio.getNombre(),
                servicio.getTipo(),
                servicio.getPorcentajeSobrePrecio(),
                precioCalculado,
                servicio.getMesesVigencia());
    }
}
