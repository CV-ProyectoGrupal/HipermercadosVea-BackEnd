package com.plaza_vea.plaza.vea.precios_promociones.servicio;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.plaza_vea.plaza.vea.precios_promociones.dto.MedioPagoDto;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.MedioPagoRepository;

@Service
public class MedioPagoService {

    private final MedioPagoRepository medioPagoRepository;

    public MedioPagoService(MedioPagoRepository medioPagoRepository) {
        this.medioPagoRepository = medioPagoRepository;
    }

    @Transactional(readOnly = true)
    public List<MedioPagoDto> listarActivos() {
        return medioPagoRepository.findByActivoTrueOrderByNombre()
                .stream().map(MedioPagoDto::de).toList();
    }
}
