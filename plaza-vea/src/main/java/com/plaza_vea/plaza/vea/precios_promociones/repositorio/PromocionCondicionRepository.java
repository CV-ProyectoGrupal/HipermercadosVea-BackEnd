package com.plaza_vea.plaza.vea.precios_promociones.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.precios_promociones.entidad.PromocionCondicion;

public interface PromocionCondicionRepository extends JpaRepository<PromocionCondicion, Long> {

    List<PromocionCondicion> findByPromocionIdIn(List<Long> promocionIds);

    List<PromocionCondicion> findByPromocionId(Long promocionId);
}
