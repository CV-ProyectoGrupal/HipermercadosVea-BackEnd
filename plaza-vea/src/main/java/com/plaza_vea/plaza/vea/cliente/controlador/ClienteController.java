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

import com.plaza_vea.plaza.vea.cliente.dto.DireccionDto;
import com.plaza_vea.plaza.vea.cliente.dto.DireccionEntradaDto;
import com.plaza_vea.plaza.vea.cliente.servicio.DireccionClienteService;
import com.plaza_vea.plaza.vea.transversal.seguridad.ClienteActual;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/** Direcciones del cliente autenticado: listar, crear, actualizar y desactivar. */
@RestController
@RequestMapping({"/api/clientes/me/direcciones", "/api/cliente/direcciones"})
@Tag(name = "Cliente", description = "Direcciones del cliente autenticado")
@SecurityRequirement(name = "bearerSupabase")
public class ClienteController {
    private final DireccionClienteService direcciones;
    private final ClienteActual clienteActual;

    public ClienteController(DireccionClienteService direcciones, ClienteActual clienteActual) {
        this.direcciones = direcciones;
        this.clienteActual = clienteActual;
    }

    @GetMapping
    public List<DireccionDto> listar() {
        return direcciones.listar(clienteActual.idActual());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DireccionDto crear(@Valid @RequestBody DireccionEntradaDto entrada) {
        return direcciones.crear(clienteActual.idActual(), entrada);
    }

    @PutMapping("/{id}")
    public DireccionDto actualizar(@PathVariable Long id, @Valid @RequestBody DireccionEntradaDto entrada) {
        return direcciones.actualizar(clienteActual.idActual(), id, entrada);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivar(@PathVariable Long id) {
        direcciones.desactivar(clienteActual.idActual(), id);
    }
}
