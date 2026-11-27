package com.plaza_vea.plaza.vea.carrito.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Entrada para agregar o cambiar la cantidad de una linea. */
public record LineaEntradaDto(
        @NotNull(message = "skuId es obligatorio")
        Long skuId,

        @Min(value = 1, message = "la cantidad debe ser al menos 1")
        int cantidad) {
}
