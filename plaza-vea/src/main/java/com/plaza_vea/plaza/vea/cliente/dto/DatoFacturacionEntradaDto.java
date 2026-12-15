package com.plaza_vea.plaza.vea.cliente.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Datos para registrar o actualizar un RUC de facturacion. */
public record DatoFacturacionEntradaDto(
        @NotBlank(message = "el RUC es obligatorio")
        @Pattern(regexp = "\\d{11}", message = "el RUC debe tener 11 digitos")
        String ruc,
        @NotBlank(message = "la razon social es obligatoria")
        String razonSocial,
        String direccionFiscal,
        boolean esPredeterminado) {
}
