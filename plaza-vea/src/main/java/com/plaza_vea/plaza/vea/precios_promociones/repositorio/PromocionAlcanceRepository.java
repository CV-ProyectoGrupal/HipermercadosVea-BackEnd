package com.plaza_vea.plaza.vea.precios_promociones.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.precios_promociones.entidad.PromocionAlcance;

public interface PromocionAlcanceRepository extends JpaRepository<PromocionAlcance, Long> {

    List<PromocionAlcance> findByPromocionIdIn(List<Long> promocionIds);

    List<PromocionAlcance> findByPromocionId(Long promocionId);
}
