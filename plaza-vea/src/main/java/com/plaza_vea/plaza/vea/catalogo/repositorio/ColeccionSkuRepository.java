package com.plaza_vea.plaza.vea.catalogo.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.catalogo.entidad.ColeccionSku;

public interface ColeccionSkuRepository extends JpaRepository<ColeccionSku, Long> {

    List<ColeccionSku> findByColeccionId(Long coleccionId);

    List<ColeccionSku> findBySkuIdIn(List<Long> skuIds);
}
