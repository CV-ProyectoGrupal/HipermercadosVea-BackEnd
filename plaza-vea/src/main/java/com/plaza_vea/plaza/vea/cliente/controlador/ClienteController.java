package com.plaza_vea.plaza.vea.cliente.controlador;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.plaza_vea.plaza.vea.cliente.dto.ClientePerfilDto;
import com.plaza_vea.plaza.vea.cliente.dto.ClientePerfilUpdateDto;
import com.plaza_vea.plaza.vea.cliente.dto.DireccionDto;
import com.plaza_vea.plaza.vea.cliente.dto.DireccionEntradaDto;
import com.plaza_vea.plaza.vea.cliente.servicio.ClienteService;
import com.plaza_vea.plaza.vea.cliente.servicio.DireccionClienteService;
import com.plaza_vea.plaza.vea.transversal.seguridad.ClienteActual;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/clientes")
@Tag(name = "Cliente", description = "Perfil y direcciones del cliente autenticado.")
@SecurityRequirement(name = "bearerSupabase")
public class ClienteController {

    private final ClienteActual clienteActual;
    private final ClienteService clienteService;
    private final DireccionClienteService direccionService;

    public ClienteController(ClienteActual clienteActual, ClienteService clienteService,
                             DireccionClienteService direccionService) {
        this.clienteActual = clienteActual;
        this.clienteService = clienteService;
        this.direccionService = direccionService;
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
    @Operation(summary = "Mis direcciones", description = "Direcciones activas del cliente autenticado.")
    public List<DireccionDto> direcciones() {
        return direccionService.listar(clienteActual.idActual());
    }

    @PostMapping("/me/direcciones")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar una direccion",
            description = "zonaId debe ser un distrito. Si es predeterminada, reemplaza a la anterior.")
    public DireccionDto crearDireccion(@Valid @RequestBody DireccionEntradaDto entrada) {
        return direccionService.crear(clienteActual.idActual(), entrada);
    }

    @DeleteMapping("/me/direcciones/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Desactivar una direccion")
    public void desactivarDireccion(@PathVariable Long id) {
        direccionService.desactivar(clienteActual.idActual(), id);
    }
}
