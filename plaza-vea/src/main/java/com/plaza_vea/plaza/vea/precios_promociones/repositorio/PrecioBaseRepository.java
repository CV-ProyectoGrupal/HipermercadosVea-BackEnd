package com.plaza_vea.plaza.vea.precios_promociones.repositorio;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.plaza_vea.plaza.vea.precios_promociones.entidad.PrecioBase;

public interface PrecioBaseRepository extends JpaRepository<PrecioBase, Long> {

    /**
     * Precios vigentes de unos SKUs para un negocio, ordenados para que el
     * motor de precios elija: primero el de tienda, luego el mas reciente.
     *
     * <p>{@code tiendaId} acota los precios especificos a ESA tienda: un precio
     * de otra tienda no debe ganarle al general. Null = solo precios generales.
     */
    @Query("""
            select pb from PrecioBase pb
             where pb.skuId in :skuIds
               and pb.negocioId = :negocioId
               and (pb.tiendaId is null or pb.tiendaId = :tiendaId)
               and pb.vigenteDesde <= :ahora
               and (pb.vigenteHasta is null or pb.vigenteHasta > :ahora)
             order by pb.skuId,
                      case when pb.tiendaId is null then 1 else 0 end,
                      pb.vigenteDesde desc
            """)
    List<PrecioBase> vigentes(@Param("skuIds") List<Long> skuIds,
                              @Param("negocioId") Long negocioId,
                              @Param("tiendaId") Long tiendaId,
                              @Param("ahora") Instant ahora);

    /** Un solo precio: el mejor vigente para el SKU en ese negocio y tienda. */
    @Query("""
            select pb from PrecioBase pb
             where pb.skuId = :skuId
               and pb.negocioId = :negocioId
               and pb.vigenteDesde <= :ahora
               and (pb.vigenteHasta is null or pb.vigenteHasta > :ahora)
               and (pb.tiendaId = :tiendaId or pb.tiendaId is null)
             order by case when pb.tiendaId is null then 1 else 0 end,
                      pb.vigenteDesde desc
            """)
    List<PrecioBase> vigentesDeSku(@Param("skuId") Long skuId,
                                   @Param("negocioId") Long negocioId,
                                   @Param("tiendaId") Long tiendaId,
                                   @Param("ahora") Instant ahora);
}
