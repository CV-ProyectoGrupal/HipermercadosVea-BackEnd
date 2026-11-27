package com.plaza_vea.plaza.vea.pagos_comprobantes.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Entrada para simular la pasarela de un pedido en pago pendiente.
 *
 * @param aprobado true si la pasarela aprueba el pago, false si lo rechaza.
 */
public record PagoSimuladoDto(
        @NotNull(message = "aprobado es obligatorio (true o false)")
        Boolean aprobado,
        String mensaje) {
}
