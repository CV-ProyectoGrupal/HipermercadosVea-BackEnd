package com.plaza_vea.plaza.vea.precios_promociones.controlador;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.plaza_vea.plaza.vea.precios_promociones.dto.OfertaDto;
import com.plaza_vea.plaza.vea.precios_promociones.servicio.OfertaService;

@RestController
@RequestMapping("/api/ofertas")
public class OfertaController {
    private final OfertaService ofertas;

    public OfertaController(OfertaService ofertas) {
        this.ofertas = ofertas;
    }

    @GetMapping
    public List<OfertaDto> listar(@RequestParam Long negocioId) {
        return ofertas.listar(negocioId);
    }
}
