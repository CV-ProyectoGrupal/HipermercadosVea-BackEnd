package com.plaza_vea.plaza.vea.precios_promociones.controlador;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.plaza_vea.plaza.vea.precios_promociones.dto.MedioPagoDto;
import com.plaza_vea.plaza.vea.precios_promociones.servicio.MedioPagoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/** Medios de pago y planes de cuotas. Publico: sin autenticacion. */
@RestController
@RequestMapping("/api/medios-pago")
@Tag(name = "5. Medios de pago",
        description = "Medios de pago activos y sus planes de cuotas para checkout.")
public class MedioPagoController {

    private final MedioPagoService medioPagoService;

    public MedioPagoController(MedioPagoService medioPagoService) {
        this.medioPagoService = medioPagoService;
    }

    @GetMapping
    @Operation(summary = "Listar medios de pago y cuotas",
            description = "Devuelve los medios de pago activos con sus planes de cuotas "
                    + "(numeroCuotas, tasaMensual y montoMinimo).")
    public List<MedioPagoDto> listar(@RequestParam(required = false) Long negocioId) {
        return medioPagoService.listar(negocioId);
    }
}
