package com.plaza_vea.plaza.vea.precios_promociones.controlador;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.plaza_vea.plaza.vea.precios_promociones.dto.MedioPagoDto;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.MedioPagoRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/medios-pago")
@Tag(name = "Precios y medios de pago", description = "Medios de pago disponibles para checkout.")
public class MedioPagoController {

    private final MedioPagoRepository medioPagoRepository;

    public MedioPagoController(MedioPagoRepository medioPagoRepository) {
        this.medioPagoRepository = medioPagoRepository;
    }

    @GetMapping
    @Operation(summary = "Listar medios de pago activos")
    public List<MedioPagoDto> listar() {
        return medioPagoRepository.findByActivoTrueOrderByIdAsc()
                .stream()
                .map(MedioPagoDto::de)
                .toList();
    }
}
