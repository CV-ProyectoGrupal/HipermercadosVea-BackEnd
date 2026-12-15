package com.plaza_vea.plaza.vea.precios_promociones.servicio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.plaza_vea.plaza.vea.organizacion.repositorio.NegocioRepository;
import com.plaza_vea.plaza.vea.precios_promociones.dto.MedioPagoDto;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.MedioPago;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.PlanCuotas;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.MedioPagoRepository;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.PlanCuotasRepository;
import com.plaza_vea.plaza.vea.transversal.error.BusinessException;
import com.plaza_vea.plaza.vea.transversal.error.ErrorCode;

/** Consulta medios de pago activos y sus planes de cuotas. */
@Service
@Transactional(readOnly = true)
public class MedioPagoService {

    private final MedioPagoRepository medioPagoRepository;
    private final PlanCuotasRepository planCuotasRepository;
    private final NegocioRepository negocioRepository;

    public MedioPagoService(MedioPagoRepository medioPagoRepository,
                            PlanCuotasRepository planCuotasRepository,
                            NegocioRepository negocioRepository) {
        this.medioPagoRepository = medioPagoRepository;
        this.planCuotasRepository = planCuotasRepository;
        this.negocioRepository = negocioRepository;
    }

    public List<MedioPagoDto> listar(Long negocioId) {
        if (negocioId != null && !negocioRepository.existsById(negocioId)) {
            throw new BusinessException(ErrorCode.RECURSO_NO_ENCONTRADO, "negocio " + negocioId);
        }

        List<MedioPago> medios = medioPagoRepository.findByActivoTrueOrderByIdAsc();
        if (medios.isEmpty()) {
            return List.of();
        }

        List<Long> medioIds = medios.stream().map(MedioPago::getId).toList();
        Map<Long, List<PlanCuotas>> planesPorMedio = new HashMap<>();
        for (PlanCuotas plan : planCuotasRepository
                .findByMedioPagoIdInAndActivoTrueOrderByNumeroCuotasAsc(medioIds)) {
            planesPorMedio.computeIfAbsent(plan.getMedioPagoId(), k -> new ArrayList<>()).add(plan);
        }

        return medios.stream()
                .map(m -> MedioPagoDto.de(m, planesPorMedio.getOrDefault(m.getId(), List.of())))
                .toList();
    }
}
