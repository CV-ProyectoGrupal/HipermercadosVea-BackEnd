package com.plaza_vea.plaza.vea.cliente.controlador;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.plaza_vea.plaza.vea.cliente.dto.ClientePerfilDto;
import com.plaza_vea.plaza.vea.cliente.dto.ClientePerfilUpdateDto;
import com.plaza_vea.plaza.vea.cliente.servicio.ClienteService;
import com.plaza_vea.plaza.vea.transversal.seguridad.ClienteActual;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/clientes")
@Tag(name = "Cliente", description = "Perfil del cliente autenticado.")
@SecurityRequirement(name = "bearerSupabase")
public class ClienteController {

    private final ClienteActual clienteActual;
    private final ClienteService clienteService;

    public ClienteController(ClienteActual clienteActual, ClienteService clienteService) {
        this.clienteActual = clienteActual;
        this.clienteService = clienteService;
    }

    @GetMapping("/me")
    @Operation(summary = "Mi perfil", description = "Devuelve el perfil del cliente autenticado.")
    public ClientePerfilDto me() {
        return ClientePerfilDto.de(clienteActual.actual());
    }

    @PutMapping("/me")
    @Operation(summary = "Actualizar mi perfil", description = "Actualiza los datos del perfil del cliente autenticado.")
    public ClientePerfilDto actualizar(@Valid @RequestBody ClientePerfilUpdateDto entrada) {
        var cliente = clienteService.actualizarPerfil(
                clienteActual.idActual(),
                entrada.nombres(),
                entrada.apellidos(),
                entrada.tipoDocumento(),
                entrada.numeroDocumento(),
                entrada.telefono(),
                entrada.fechaNacimiento());
        return ClientePerfilDto.de(cliente);
    }
}
