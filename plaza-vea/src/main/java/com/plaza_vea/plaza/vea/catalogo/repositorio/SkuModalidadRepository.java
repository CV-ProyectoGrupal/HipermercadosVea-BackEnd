package com.plaza_vea.plaza.vea.catalogo.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.catalogo.entidad.SkuModalidad;
import com.plaza_vea.plaza.vea.catalogo.entidad.SkuModalidadId;
import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;

public interface SkuModalidadRepository extends JpaRepository<SkuModalidad, SkuModalidadId> {

    List<SkuModalidad> findBySkuId(Long skuId);

    List<SkuModalidad> findBySkuIdAndModalidad(Long skuId, ModalidadEntrega modalidad);

    List<SkuModalidad> findBySkuIdIn(List<Long> skuIds);
}
