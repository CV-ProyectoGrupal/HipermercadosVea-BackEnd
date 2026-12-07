package com.plaza_vea.plaza.vea.organizacion.controlador;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.plaza_vea.plaza.vea.organizacion.dto.NegocioDto;
import com.plaza_vea.plaza.vea.organizacion.servicio.NegocioService;

@RestController
@RequestMapping("/api/negocios")
public class NegocioController {

    private final NegocioService negocioService;

    public NegocioController(NegocioService negocioService) {
        this.negocioService = negocioService;
    }

    @GetMapping
    public List<NegocioDto> listarActivos() {
        return negocioService.listarActivos();
    }
}
