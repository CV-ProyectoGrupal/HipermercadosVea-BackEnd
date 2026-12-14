package com.plaza_vea.plaza.vea.cliente.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Size;

public record ClientePerfilUpdateDto(
        @Size(max = 120) String nombres,
        @Size(max = 120) String apellidos,
        @Size(max = 20) String tipoDocumento,
        @Size(max = 20) String numeroDocumento,
        @Size(max = 30) String telefono,
        LocalDate fechaNacimiento) {
}
