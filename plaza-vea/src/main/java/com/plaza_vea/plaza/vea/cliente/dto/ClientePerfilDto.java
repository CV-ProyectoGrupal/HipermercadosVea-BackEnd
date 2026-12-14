package com.plaza_vea.plaza.vea.cliente.dto;

import java.time.LocalDate;

import com.plaza_vea.plaza.vea.cliente.entidad.Cliente;

public record ClientePerfilDto(
        Long id,
        String email,
        String nombres,
        String apellidos,
        String tipoDocumento,
        String numeroDocumento,
        String telefono,
        LocalDate fechaNacimiento) {

    public static ClientePerfilDto de(Cliente c) {
        return new ClientePerfilDto(
                c.getId(),
                c.getEmail(),
                c.getNombres(),
                c.getApellidos(),
                c.getTipoDocumento(),
                c.getNumeroDocumento(),
                c.getTelefono(),
                c.getFechaNacimiento());
    }
}
