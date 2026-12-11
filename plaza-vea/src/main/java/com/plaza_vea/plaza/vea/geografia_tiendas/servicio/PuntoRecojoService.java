package com.plaza_vea.plaza.vea.geografia_tiendas.servicio;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.plaza_vea.plaza.vea.geografia_tiendas.dto.PuntoRecojoDto;
import com.plaza_vea.plaza.vea.geografia_tiendas.repositorio.PuntoRecojoRepository;

@Service
@Transactional(readOnly = true)
public class PuntoRecojoService {
    private final PuntoRecojoRepository puntosRecojo;

    public PuntoRecojoService(PuntoRecojoRepository puntosRecojo) {
        this.puntosRecojo = puntosRecojo;
    }

    public List<PuntoRecojoDto> listar(Long tiendaId) {
        return puntosRecojo.findByTiendaIdAndActivoTrueOrderByNombre(tiendaId).stream()
                .map(punto -> new PuntoRecojoDto(
                        punto.getId(), punto.getTiendaId(), punto.getNombre(), punto.getDireccion(),
                        punto.getLatitud(), punto.getLongitud(), punto.isActivo()))
                .toList();
    }
}
