package com.plaza_vea.plaza.vea.catalogo.controlador;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.plaza_vea.plaza.vea.catalogo.dto.MarcaDto;
import com.plaza_vea.plaza.vea.catalogo.servicio.MarcaService;

@RestController
@RequestMapping("/api")
public class MarcaController {
    private final MarcaService marcas;

    public MarcaController(MarcaService marcas) {
        this.marcas = marcas;
    }

    @GetMapping("/marcas")
    public List<MarcaDto> listar() {
        return marcas.listar();
    }
}
