package com.plaza_vea.plaza.vea.precios_promociones.servicio;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.plaza_vea.plaza.vea.precios_promociones.dto.OfertaDto;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.PromocionRepository;

@Service
@Transactional(readOnly = true)
public class OfertaService {
    private final PromocionRepository promociones;

    public OfertaService(PromocionRepository promociones) {
        this.promociones = promociones;
    }

    public List<OfertaDto> listar(Long negocioId) {
        return promociones.automaticas(Instant.now(), negocioId).stream()
                .map(promocion -> new OfertaDto(
                        promocion.getNombre(), promocion.getTipo(), promocion.getValor(),
                        promocion.getIniciaEn(), promocion.getTerminaEn(),
                        promocion.isMuestraCuentaRegresiva()))
                .toList();
    }
}
