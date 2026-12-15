package com.plaza_vea.plaza.vea.catalogo.servicio;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.plaza_vea.plaza.vea.catalogo.dto.ServicioAdicionalDto;
import com.plaza_vea.plaza.vea.catalogo.entidad.Sku;
import com.plaza_vea.plaza.vea.catalogo.entidad.SkuServicio;
import com.plaza_vea.plaza.vea.catalogo.repositorio.ServicioAdicionalRepository;
import com.plaza_vea.plaza.vea.catalogo.repositorio.SkuRepository;
import com.plaza_vea.plaza.vea.catalogo.repositorio.SkuServicioRepository;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.PrecioBase;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.PrecioBaseRepository;
import com.plaza_vea.plaza.vea.transversal.dinero.Dinero;
import com.plaza_vea.plaza.vea.transversal.error.BusinessException;
import com.plaza_vea.plaza.vea.transversal.error.ErrorCode;

/** Consulta servicios adicionales activos asociados a un SKU. */
@Service
@Transactional(readOnly = true)
public class ServicioAdicionalService {

    private final SkuRepository skuRepository;
    private final SkuServicioRepository skuServicioRepository;
    private final ServicioAdicionalRepository servicioAdicionalRepository;
    private final PrecioBaseRepository precioBaseRepository;

    public ServicioAdicionalService(SkuRepository skuRepository,
                                    SkuServicioRepository skuServicioRepository,
                                    ServicioAdicionalRepository servicioAdicionalRepository,
                                    PrecioBaseRepository precioBaseRepository) {
        this.skuRepository = skuRepository;
        this.skuServicioRepository = skuServicioRepository;
        this.servicioAdicionalRepository = servicioAdicionalRepository;
        this.precioBaseRepository = precioBaseRepository;
    }

    public List<ServicioAdicionalDto> listarPorSku(Long skuId, Long negocioId) {
        skuRepository.findById(skuId)
                .filter(Sku::isActivo)
                .orElseThrow(() -> new BusinessException(ErrorCode.SKU_NO_ENCONTRADO));

        List<Long> servicioIds = skuServicioRepository.findBySkuId(skuId).stream()
                .map(SkuServicio::getServicioId)
                .toList();
        if (servicioIds.isEmpty()) {
            return List.of();
        }

        BigDecimal precioSku = precioBaseDeSku(skuId, negocioId);

        return servicioAdicionalRepository.findByIdInAndActivoTrueOrderByIdAsc(servicioIds)
                .stream()
                .map(s -> ServicioAdicionalDto.de(s,
                        precioSku == null ? null : Dinero.porcentaje(precioSku, s.getPorcentajeSobrePrecio())))
                .toList();
    }

    private BigDecimal precioBaseDeSku(Long skuId, Long negocioId) {
        if (negocioId == null) {
            return null;
        }
        List<PrecioBase> vigentes = precioBaseRepository.vigentesDeSku(
                skuId, negocioId, null, Instant.now());
        return vigentes.isEmpty() ? null : vigentes.get(0).getPrecio();
    }
}
