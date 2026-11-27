package com.plaza_vea.plaza.vea.carrito.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Entrada para crear un carrito: negocio, distrito y modalidad. */
public record CarritoEntradaDto(
        @NotNull(message = "negocioId es obligatorio")
        Long negocioId,

        @NotNull(message = "distritoId es obligatorio")
        Long distritoId,

        @NotNull(message = "modalidad es obligatoria")
        com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega modalidad) {
}
