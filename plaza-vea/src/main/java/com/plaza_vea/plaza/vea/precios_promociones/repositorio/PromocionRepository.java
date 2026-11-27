package com.plaza_vea.plaza.vea.precios_promociones.repositorio;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.plaza_vea.plaza.vea.precios_promociones.entidad.Promocion;

public interface PromocionRepository extends JpaRepository<Promocion, Long> {

    /**
     * Promociones automaticas candidatas: activas, vigentes, del negocio o sin
     * negocio, de un tipo soportado, y que NO esten ligadas a ningun cupon
     * (esas solo entran con su cupon en el carrito).
     *
     * <p>Orden: mayor prioridad primero; en empate, mayor valor.
     */
    @Query("""
            select p from Promocion p
             where p.activa = true
               and p.iniciaEn <= :ahora
               and p.terminaEn > :ahora
               and p.tipo in ('descuento_monto', 'descuento_porcentaje')
               and (p.negocioId is null or p.negocioId = :negocioId)
               and not exists (select 1 from Cupon c where c.promocionId = p.id)
             order by p.prioridad desc, p.valor desc
            """)
    List<Promocion> automaticas(@Param("ahora") Instant ahora, @Param("negocioId") Long negocioId);

    /** Todas las promociones vigentes de un negocio (incluidas las ligadas a cupon). */
    @Query("""
            select p from Promocion p
             where p.activa = true
               and p.iniciaEn <= :ahora
               and p.terminaEn > :ahora
               and (p.negocioId is null or p.negocioId = :negocioId)
             order by p.prioridad desc, p.valor desc
            """)
    List<Promocion> vigentes(@Param("ahora") Instant ahora, @Param("negocioId") Long negocioId);
}
