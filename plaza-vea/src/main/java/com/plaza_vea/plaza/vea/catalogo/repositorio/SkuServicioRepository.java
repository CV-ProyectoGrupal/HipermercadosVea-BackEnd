package com.plaza_vea.plaza.vea.catalogo.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.catalogo.entidad.SkuServicio;
import com.plaza_vea.plaza.vea.catalogo.entidad.SkuServicioId;

public interface SkuServicioRepository extends JpaRepository<SkuServicio, SkuServicioId> {

    List<SkuServicio> findBySkuId(Long skuId);
}
