package com.plaza_vea.plaza.vea.geografia_tiendas.dto;

/** Tienda que atiende una zona para un negocio. */
public record TiendaCoberturaDto(
        Long id,
        String codigo,
        String nombre,
        String direccion,
        boolean admiteRecojo,
        boolean admiteDelivery) {
}
