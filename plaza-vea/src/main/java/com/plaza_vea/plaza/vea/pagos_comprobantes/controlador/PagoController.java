package com.plaza_vea.plaza.vea.pagos_comprobantes.controlador;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.plaza_vea.plaza.vea.pagos_comprobantes.dto.PagoSimuladoDto;
import com.plaza_vea.plaza.vea.pagos_comprobantes.servicio.PagoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/** Pasarela de pago simulada. Requiere autenticacion. */
@RestController
@RequestMapping("/api/pedidos/{numero}/pago")
@Tag(name = "6. Pago simulado",
        description = "Simula la pasarela de un pedido en pago pendiente.")
@SecurityRequirement(name = "bearerSupabase")
public class PagoController {

    private final PagoService pagoService;

    public PagoController(PagoService pagoService) {
        this.pagoService = pagoService;
    }

    @PostMapping
    @Operation(summary = "Simular el resultado del pago",
            description = "Aprobado: el pedido pasa a pagado, se consume el stock "
                    + "reservado y se registra la venta. Rechazado: el pedido pasa a "
                    + "pago_rechazado, se libera el stock y el cupo del slot. Un pedido "
                    + "que no este en pago_pendiente no puede pagarse otra vez.")
    public PagoService.PedidoDto simular(@PathVariable String numero,
                                         @Valid @RequestBody PagoSimuladoDto simulacion) {
        return pagoService.simularPorNumero(numero, simulacion);
    }
}
