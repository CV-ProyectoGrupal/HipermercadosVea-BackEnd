package com.plaza_vea.plaza.vea.geografia_tiendas.controlador;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.plaza_vea.plaza.vea.geografia_tiendas.dto.PuntoRecojoDto;
import com.plaza_vea.plaza.vea.geografia_tiendas.servicio.PuntoRecojoService;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/puntos-recojo")
public class PuntoRecojoController {
    private final PuntoRecojoService puntosRecojo;

    public PuntoRecojoController(PuntoRecojoService puntosRecojo) {
        this.puntosRecojo = puntosRecojo;
    }

    @GetMapping
    @Operation(summary = "Listar puntos de recojo activos de una tienda",
            description = "Devuelve los puntos ordenados por nombre.")
    public List<PuntoRecojoDto> listar(@RequestParam Long tiendaId) {
        return puntosRecojo.listar(tiendaId);
    }
}
