package com.plaza_vea.plaza.vea.carrito.controlador;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.plaza_vea.plaza.vea.carrito.dto.CarritoCreadoDto;
import com.plaza_vea.plaza.vea.carrito.dto.CarritoDto;
import com.plaza_vea.plaza.vea.carrito.dto.CarritoEntradaDto;
import com.plaza_vea.plaza.vea.carrito.dto.CuponEntradaDto;
import com.plaza_vea.plaza.vea.carrito.dto.LineaEntradaDto;
import com.plaza_vea.plaza.vea.carrito.servicio.CarritoService;
import com.plaza_vea.plaza.vea.precios_promociones.dto.CotizacionDto;
import com.plaza_vea.plaza.vea.transversal.seguridad.ClienteActual;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Carrito. Publico: el anonimo se identifica con la cabecera
 * {@code X-Carrito-Token} que recibe al crearlo.
 */
@RestController
@RequestMapping("/api/carritos")
@Tag(name = "4. Carrito",
        description = "Creacion, lineas, cupones y cotizacion. "
                + "El carrito anonimo se identifica con la cabecera X-Carrito-Token.")
public class CarritoController {

    public static final String CABECERA_TOKEN = "X-Carrito-Token";

    private final CarritoService carritoService;
    private final ClienteActual clienteActual;

    public CarritoController(CarritoService carritoService, ClienteActual clienteActual) {
        this.carritoService = carritoService;
        this.clienteActual = clienteActual;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear carrito",
            description = "Resuelve la tienda a partir de la cobertura. Si no hay "
                    + "cobertura para negocio + distrito + modalidad, rechaza con "
                    + "SIN_COBERTURA_ZONA. El carrito anonimo devuelve un token para "
                    + "las siguientes llamadas; si la peticion esta autenticada, el "
                    + "carrito queda ligado al cliente.")
    public CarritoCreadoDto crear(@Valid @RequestBody CarritoEntradaDto entrada) {
        Long clienteId = clienteActual.idOPcional();
        return carritoService.crear(entrada.negocioId(), entrada.distritoId(),
                entrada.modalidad(), clienteId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver carrito con sus lineas")
    public CarritoDto ver(@PathVariable Long id,
                          @RequestHeader(value = CABECERA_TOKEN, required = false) UUID token) {
        return carritoService.ver(id, token, clienteActual.idOPcional());
    }

    @PostMapping("/{id}/lineas")
    @Operation(summary = "Agregar linea o cambiar su cantidad",
            description = "Valida SKU activo, modalidad permitida para ese SKU y "
                    + "distrito, stock suficiente en la tienda y limite Express "
                    + "(unidades totales del carrito). Reserva stock con vencimiento.")
    public CarritoDto agregar(@PathVariable Long id,
                              @Valid @RequestBody LineaEntradaDto entrada,
                              @RequestHeader(value = CABECERA_TOKEN, required = false) UUID token) {
        return carritoService.agregarLinea(id, entrada.skuId(), entrada.cantidad(), token, clienteActual.idOPcional());
    }

    @PutMapping("/{id}/lineas/{skuId}")
    @Operation(summary = "Cambiar la cantidad de una linea")
    public CarritoDto cambiarCantidad(@PathVariable Long id,
                                      @PathVariable Long skuId,
                                      @Valid @RequestBody LineaEntradaDto entrada,
                                      @RequestHeader(value = CABECERA_TOKEN, required = false)
                                      UUID token) {
        return carritoService.cambiarCantidad(id, skuId, entrada.cantidad(), token, clienteActual.idOPcional());
    }

    @DeleteMapping("/{id}/lineas/{skuId}")
    @Operation(summary = "Quitar linea y liberar su reserva de stock")
    public CarritoDto quitarLinea(@PathVariable Long id,
                                  @PathVariable Long skuId,
                                  @RequestHeader(value = CABECERA_TOKEN, required = false)
                                  UUID token) {
        return carritoService.quitarLinea(id, skuId, token, clienteActual.idOPcional());
    }

    @PostMapping("/{id}/cupones")
    @Operation(summary = "Aplicar cupon por codigo",
            description = "Valida que este activo, vigente, no supere sus usos maximos "
                    + "ni los usos por cliente, y el monto minimo.")
    public CarritoDto aplicarCupon(@PathVariable Long id,
                                   @Valid @RequestBody CuponEntradaDto entrada,
                                   @RequestHeader(value = CABECERA_TOKEN, required = false)
                                   UUID token) {
        return carritoService.aplicarCupon(id, entrada.codigo(), token, clienteActual.idOPcional());
    }

    @DeleteMapping("/{id}/cupones/{codigo}")
    @Operation(summary = "Quitar cupon del carrito")
    public CarritoDto quitarCupon(@PathVariable Long id,
                                  @PathVariable String codigo,
                                  @RequestHeader(value = CABECERA_TOKEN, required = false)
                                  UUID token) {
        return carritoService.quitarCupon(id, codigo, token, clienteActual.idOPcional());
    }

    @GetMapping("/{id}/cotizacion")
    @Operation(summary = "Cotizar el carrito",
            description = "Devuelve por linea precio, descuentos y total, y los totales "
                    + "generales. Acepta opcionalmente medioPagoId para incluir su "
                    + "descuento.")
    public CotizacionDto cotizar(@PathVariable Long id,
                                 @RequestParam(required = false) Long medioPagoId,
                                 @RequestHeader(value = CABECERA_TOKEN, required = false)
                                 UUID token) {
        return carritoService.cotizar(id, medioPagoId, token, clienteActual.idOPcional());
    }
}
