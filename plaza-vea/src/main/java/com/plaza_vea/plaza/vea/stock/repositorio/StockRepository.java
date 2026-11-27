package com.plaza_vea.plaza.vea.stock.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.plaza_vea.plaza.vea.stock.entidad.Stock;

public interface StockRepository extends JpaRepository<Stock, Long> {

    Optional<Stock> findBySkuIdAndTiendaId(Long skuId, Long tiendaId);

    List<Stock> findByTiendaIdAndSkuIdIn(Long tiendaId, List<Long> skuIds);

    /** Disponible para venta real = disponible menos ya reservado. */
    @Query("""
            select coalesce(sum(s.cantidadDisponible - s.cantidadReservada), 0)
              from Stock s
             where s.skuId = :skuId and s.tiendaId = :tiendaId
            """)
    int libreEn(@Param("skuId") Long skuId, @Param("tiendaId") Long tiendaId);
}
