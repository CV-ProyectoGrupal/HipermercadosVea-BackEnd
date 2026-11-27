package com.plaza_vea.plaza.vea.catalogo.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.plaza_vea.plaza.vea.catalogo.entidad.Sku;

public interface SkuRepository extends JpaRepository<Sku, Long> {

    List<Sku> findByProductoIdAndActivoTrueOrderByCodigo(Long productoId);

    List<Sku> findByProductoIdInAndActivoTrue(List<Long> productoIds);

    List<Sku> findByIdInAndActivoTrue(List<Long> ids);

    Optional<Sku> findByCodigoAndActivoTrue(String codigo);

    @Query("select s.productoId from Sku s where s.id in :ids")
    List<Long> productosDeSkus(@Param("ids") List<Long> ids);
}
