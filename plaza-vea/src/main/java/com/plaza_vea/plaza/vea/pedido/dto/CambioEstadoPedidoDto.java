package com.plaza_vea.plaza.vea.pedido.dto;

import jakarta.validation.constraints.NotBlank;

/** Solicitud de cambio de estado operativo de un pedido (admin). */
public record CambioEstadoPedidoDto(
        @NotBlank String estado,
        String comentario) {
}
