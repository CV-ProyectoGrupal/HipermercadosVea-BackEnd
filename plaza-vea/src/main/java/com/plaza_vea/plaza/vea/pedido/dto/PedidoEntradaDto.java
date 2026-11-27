package com.plaza_vea.plaza.vea.pedido.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Entrada para crear un pedido desde un carrito.
 *
 * <p>Segun la modalidad:
 * <ul>
 *   <li>delivery (express o programado): {@code direccionId} obligatorio</li>
 *   <li>recojo: {@code puntoRecojoId} obligatorio</li>
 *   <li>programado o recojo: {@code slotId} obligatorio; en express no aplica</li>
 * </ul>
 */
public record PedidoEntradaDto(
        @NotNull(message = "carritoId es obligatorio")
        Long carritoId,

        @NotNull(message = "medioPagoId es obligatorio")
        Long medioPagoId,

        Long direccionId,

        Long puntoRecojoId,

        Long slotId) {
}
