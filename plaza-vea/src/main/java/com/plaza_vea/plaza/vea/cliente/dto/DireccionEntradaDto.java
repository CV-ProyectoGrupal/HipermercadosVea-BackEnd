package com.plaza_vea.plaza.vea.cliente.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Datos necesarios para registrar una direccion. */
public record DireccionEntradaDto(
        String alias,
        @NotBlank(message = "la direccion es obligatoria") String direccion,
        String referencia,
        @NotNull(message = "zonaId es obligatorio") @Positive Long zonaId,
        boolean esPredeterminada) {
}
