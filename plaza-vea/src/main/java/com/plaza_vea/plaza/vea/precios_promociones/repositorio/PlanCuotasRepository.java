package com.plaza_vea.plaza.vea.precios_promociones.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.precios_promociones.entidad.PlanCuotas;

public interface PlanCuotasRepository extends JpaRepository<PlanCuotas, Long> {

    List<PlanCuotas> findByMedioPagoIdInAndActivoTrueOrderByNumeroCuotasAsc(List<Long> medioPagoIds);
}
