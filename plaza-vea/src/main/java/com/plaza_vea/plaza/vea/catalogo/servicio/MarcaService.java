package com.plaza_vea.plaza.vea.catalogo.servicio;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.plaza_vea.plaza.vea.catalogo.dto.MarcaDto;
import com.plaza_vea.plaza.vea.catalogo.repositorio.MarcaRepository;

@Service
@Transactional(readOnly = true)
public class MarcaService {
    private final MarcaRepository marcas;

    public MarcaService(MarcaRepository marcas) {
        this.marcas = marcas;
    }

    public List<MarcaDto> listar() {
        return marcas.findAllByOrderByNombre().stream()
                .map(marca -> new MarcaDto(marca.getId(), marca.getNombre(), marca.getSlug(),
                        marca.isEsPropia(), marca.getLogoUrl()))
                .toList();
    }
}
