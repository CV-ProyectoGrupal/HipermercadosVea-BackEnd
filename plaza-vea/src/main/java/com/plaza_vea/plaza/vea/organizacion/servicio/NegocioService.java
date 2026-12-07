package com.plaza_vea.plaza.vea.organizacion.servicio;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.plaza_vea.plaza.vea.organizacion.dto.NegocioDto;
import com.plaza_vea.plaza.vea.organizacion.repositorio.NegocioRepository;

@Service
@Transactional(readOnly = true)
public class NegocioService {

    private final NegocioRepository negocioRepository;

    public NegocioService(NegocioRepository negocioRepository) {
        this.negocioRepository = negocioRepository;
    }

    public List<NegocioDto> listarActivos() {
        return negocioRepository.findByActivoTrue().stream()
                .filter(negocio -> negocio.isActivo())
                .map(negocio -> new NegocioDto(negocio.getId(), negocio.getCodigo(),
                        negocio.getNombre(), negocio.getTipo()))
                .toList();
    }
}
