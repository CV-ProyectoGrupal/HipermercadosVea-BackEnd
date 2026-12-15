package com.plaza_vea.plaza.vea.cliente.controlador;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.plaza_vea.plaza.vea.cliente.dto.DatoFacturacionDto;
import com.plaza_vea.plaza.vea.cliente.dto.DatoFacturacionEntradaDto;
import com.plaza_vea.plaza.vea.cliente.servicio.DatoFacturacionService;
import com.plaza_vea.plaza.vea.transversal.seguridad.ClienteActual;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/** Datos de facturacion del cliente autenticado: listar, crear y actualizar. */
@RestController
@RequestMapping({"/api/clientes/me/facturacion", "/api/cliente/facturacion"})
@Tag(name = "Cliente", description = "Datos de facturacion del cliente autenticado")
@SecurityRequirement(name = "bearerSupabase")
public class FacturacionClienteController {

    private final DatoFacturacionService facturacion;
    private final ClienteActual clienteActual;

    public FacturacionClienteController(DatoFacturacionService facturacion, ClienteActual clienteActual) {
        this.facturacion = facturacion;
        this.clienteActual = clienteActual;
    }

    @GetMapping
    @Operation(summary = "Listar datos de facturacion",
            description = "Devuelve los RUC registrados por el cliente autenticado.")
    public List<DatoFacturacionDto> listar() {
        return facturacion.listar(clienteActual.idActual());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar dato de facturacion",
            description = "Crea un RUC y razon social; si esPredeterminado=true desmarca el anterior.")
    public DatoFacturacionDto crear(@Valid @RequestBody DatoFacturacionEntradaDto entrada) {
        return facturacion.crear(clienteActual.idActual(), entrada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar dato de facturacion",
            description = "Actualiza un RUC propio; devuelve 403 si pertenece a otro cliente.")
    public DatoFacturacionDto actualizar(@PathVariable Long id,
                                         @Valid @RequestBody DatoFacturacionEntradaDto entrada) {
        return facturacion.actualizar(clienteActual.idActual(), id, entrada);
    }
}
