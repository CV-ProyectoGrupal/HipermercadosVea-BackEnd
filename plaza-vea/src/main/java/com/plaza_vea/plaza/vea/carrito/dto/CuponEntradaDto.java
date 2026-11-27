package com.plaza_vea.plaza.vea.carrito.dto;

import jakarta.validation.constraints.NotBlank;

/** Entrada para aplicar un cupon por su codigo. */
public record CuponEntradaDto(
        @NotBlank(message = "el codigo del cupon es obligatorio")
        String codigo) {
}
