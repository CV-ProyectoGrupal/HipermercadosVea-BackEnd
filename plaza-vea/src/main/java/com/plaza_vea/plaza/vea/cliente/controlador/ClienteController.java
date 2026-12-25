package com.plaza_vea.plaza.vea.cliente.controlador;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.plaza_vea.plaza.vea.cliente.dto.ClientePerfilDto;
import com.plaza_vea.plaza.vea.cliente.dto.ClientePerfilUpdateDto;
import com.plaza_vea.plaza.vea.cliente.dto.DireccionClienteDto;
import com.plaza_vea.plaza.vea.cliente.dto.DireccionClienteEntradaDto;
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

    @GetMapping("/me/direcciones")
    @Operation(summary = "Mis direcciones", description = "Lista las direcciones activas del cliente autenticado.")
    public List<DireccionClienteDto> direcciones() {
        return clienteService.listarDirecciones(clienteActual.idActual())
                .stream()
                .map(DireccionClienteDto::de)
                .toList();
    }

    @PostMapping("/me/direcciones")
    @Operation(summary = "Crear dirección", description = "Registra una nueva dirección para el cliente autenticado.")
    public DireccionClienteDto crearDireccion(@Valid @RequestBody DireccionClienteEntradaDto entrada) {
        var direccion = clienteService.crearDireccion(
                clienteActual.idActual(),
                entrada.alias(),
                entrada.direccion(),
                entrada.referencia(),
                entrada.zonaId(),
                entrada.esPredeterminada());
        return DireccionClienteDto.de(direccion);
    }

    @DeleteMapping("/me/direcciones/{id}")
    @Operation(summary = "Eliminar dirección", description = "Desactiva una dirección del cliente autenticado.")
    public void eliminarDireccion(@PathVariable Long id) {
        clienteService.eliminarDireccion(clienteActual.idActual(), id);
    }
}
