package com.plaza_vea.plaza.vea.cliente.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DireccionClienteEntradaDto(
        @Size(max = 60) String alias,
        @NotBlank @Size(max = 300) String direccion,
        @Size(max = 300) String referencia,
        @NotNull Long zonaId,
        boolean esPredeterminada) {
}
