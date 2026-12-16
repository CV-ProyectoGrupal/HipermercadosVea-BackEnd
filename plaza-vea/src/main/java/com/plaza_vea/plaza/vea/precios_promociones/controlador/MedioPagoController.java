package com.plaza_vea.plaza.vea.precios_promociones.controlador;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.plaza_vea.plaza.vea.precios_promociones.dto.MedioPagoDto;
import com.plaza_vea.plaza.vea.precios_promociones.servicio.MedioPagoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/** Medios de pago activos. Publico: el checkout los lista antes de pagar. */
@RestController
@RequestMapping("/api/medios-pago")
@Tag(name = "2. Precios y promociones", description = "Medios de pago activos")
public class MedioPagoController {

    private final MedioPagoService medioPagoService;

    public MedioPagoController(MedioPagoService medioPagoService) {
        this.medioPagoService = medioPagoService;
    }

    @GetMapping
    @Operation(summary = "Listar medios de pago activos")
    public List<MedioPagoDto> listar() {
        return medioPagoService.listarActivos();
    }
}
