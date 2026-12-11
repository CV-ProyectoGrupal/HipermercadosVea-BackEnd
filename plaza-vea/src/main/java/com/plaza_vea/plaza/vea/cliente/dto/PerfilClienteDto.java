package com.plaza_vea.plaza.vea.cliente.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.plaza_vea.plaza.vea.cliente.entidad.Cliente;

/** Perfil del cliente autenticado, con todos los campos de la entidad. */
public record PerfilClienteDto(
        Long id,
        UUID authUserId,
        String email,
        String nombres,
        String apellidos,
        String tipoDocumento,
        String numeroDocumento,
        String telefono,
        LocalDate fechaNacimiento,
        boolean activo,
        Instant creadoEn) {

    public static PerfilClienteDto de(Cliente cliente) {
        return new PerfilClienteDto(cliente.getId(), cliente.getAuthUserId(), cliente.getEmail(),
                cliente.getNombres(), cliente.getApellidos(), cliente.getTipoDocumento(),
                cliente.getNumeroDocumento(), cliente.getTelefono(), cliente.getFechaNacimiento(),
                cliente.isActivo(), cliente.getCreadoEn());
    }
}
