package com.plaza_vea.plaza.vea.cliente.controlador;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.plaza_vea.plaza.vea.cliente.dto.PerfilClienteDto;
import com.plaza_vea.plaza.vea.cliente.dto.PerfilClienteEntradaDto;
import com.plaza_vea.plaza.vea.cliente.servicio.ClienteService;
import com.plaza_vea.plaza.vea.transversal.seguridad.ClienteActual;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/clientes/me")
@Tag(name = "Perfil del cliente")
@SecurityRequirement(name = "bearerSupabase")
public class PerfilClienteController {
    private final ClienteService clientes;
    private final ClienteActual clienteActual;

    public PerfilClienteController(ClienteService clientes, ClienteActual clienteActual) {
        this.clientes = clientes;
        this.clienteActual = clienteActual;
    }

    @GetMapping
    @Operation(summary = "Consultar mi perfil")
    public PerfilClienteDto consultar() {
        return clientes.consultarPerfil(clienteActual.idActual());
    }

    @PutMapping
    @Operation(summary = "Actualizar mi perfil",
            description = "Reemplaza nombres, apellidos, telefono y documento. Los opcionales omitidos "
                    + "se eliminan. Tipo y numero de documento deben enviarse juntos o ambos nulos.")
    public PerfilClienteDto actualizar(@Valid @RequestBody PerfilClienteEntradaDto entrada) {
        return clientes.actualizarPerfil(clienteActual.idActual(), entrada);
    }
}
