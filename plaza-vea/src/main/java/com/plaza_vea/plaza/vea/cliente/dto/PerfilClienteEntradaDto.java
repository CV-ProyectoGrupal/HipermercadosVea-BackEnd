package com.plaza_vea.plaza.vea.cliente.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Datos editables del perfil. Los opcionales omitidos se eliminan al actualizar. */
public record PerfilClienteEntradaDto(
        @NotBlank(message = "los nombres son obligatorios") String nombres,
        @NotBlank(message = "los apellidos son obligatorios") String apellidos,
        String telefono,
        @Pattern(regexp = "(?i)(dni|ce|pasaporte|ruc)",
                message = "tipoDocumento debe ser dni, ce, pasaporte o ruc") String tipoDocumento,
        String numeroDocumento) {
}
