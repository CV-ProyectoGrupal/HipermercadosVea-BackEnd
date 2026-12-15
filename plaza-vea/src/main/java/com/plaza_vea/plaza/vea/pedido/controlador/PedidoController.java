package com.plaza_vea.plaza.vea.pedido.controlador;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.plaza_vea.plaza.vea.pedido.dto.PedidoDetalleDto;
import com.plaza_vea.plaza.vea.pedido.dto.PedidoEntradaDto;
import com.plaza_vea.plaza.vea.pedido.dto.PedidoResumenDto;
import com.plaza_vea.plaza.vea.pedido.dto.PedidoSeguimientoDto;
import com.plaza_vea.plaza.vea.pedido.servicio.PedidoService;
import com.plaza_vea.plaza.vea.transversal.paginacion.PageResponse;
import com.plaza_vea.plaza.vea.transversal.paginacion.Paginacion;
import com.plaza_vea.plaza.vea.transversal.seguridad.ClienteActual;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/** Pedidos. Requiere autenticacion (Bearer Supabase o cabecera dev). */
@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "4. Pedidos",
        description = "Crear pedido desde un carrito, mis pedidos y detalle por numero. "
                + "Requiere autenticacion.")
@SecurityRequirement(name = "bearerSupabase")
public class PedidoController {

    private final PedidoService pedidoService;
    private final ClienteActual clienteActual;

    public PedidoController(PedidoService pedidoService, ClienteActual clienteActual) {
        this.pedidoService = pedidoService;
        this.clienteActual = clienteActual;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear pedido desde un carrito",
            description = "Requiere cliente identificado; si el carrito era anonimo se "
                    + "asocia al cliente. Crea un grupo de entrega por vendedor distinto, "
                    + "congela precios y descuentos, reserva el slot (obligatorio en "
                    + "programado y recojo) y pasa las reservas de stock a confirmadas. "
                    + "Estado inicial: pago_pendiente.")
    public PedidoResumenDto crear(@Valid @RequestBody PedidoEntradaDto entrada) {
        return pedidoService.crear(entrada, clienteActual.idActual());
    }

    @GetMapping
    @Operation(summary = "Mis pedidos (paginado)",
            description = "Un cliente solo ve sus propios pedidos. Tamano maximo 50.")
    public PageResponse<PedidoResumenDto> misPedidos(Pageable pageable) {
        Long clienteId = clienteActual.idActual();
        return Paginacion.de(
                pedidoService.listarDelCliente(clienteId,
                        Paginacion.pageable(pageable.getPageNumber(), pageable.getPageSize())),
                r -> r);
    }

    @GetMapping("/{numero}")
    @Operation(summary = "Detalle de un pedido por numero",
            description = "Grupos, lineas, descuentos, pagos e historial de estados. "
                    + "Un cliente solo ve sus propios pedidos.")
    public PedidoDetalleDto detalle(@PathVariable String numero) {
        return pedidoService.detalle(numero, clienteActual.idActual());
    }

    @GetMapping("/{numero}/seguimiento")
    @Operation(summary = "Consultar seguimiento de mi pedido",
            description = "Estado del pedido, grupos de entrega e historial cronologico. "
                    + "Solo accesible al cliente propietario. Incluye codigoRecojo en grupos con modalidad recojo.")
    public PedidoSeguimientoDto seguimiento(@PathVariable String numero) {
        return pedidoService.seguimiento(numero, clienteActual.idActual());
    }
}
