package com.plaza_vea.plaza.vea.precios_promociones.repositorio;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.plaza_vea.plaza.vea.precios_promociones.entidad.MedioPago;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.ReglaDescuentoMedioPago;

public interface MedioPagoRepository extends JpaRepository<MedioPago, Long> {

    Optional<MedioPago> findByCodigoIgnoreCaseAndActivoTrue(String codigo);

    Optional<MedioPago> findByIdAndActivoTrue(Long id);

    List<MedioPago> findByActivoTrueOrderByNombre();

    /** Regla de descuento vigente de un medio de pago para un negocio. */
    @Query("""
            select r from ReglaDescuentoMedioPago r
             where r.medioPagoId = :medioPagoId
               and r.activa = true
               and r.iniciaEn <= :ahora
               and r.terminaEn > :ahora
               and (r.negocioId is null or r.negocioId = :negocioId)
             order by case when r.negocioId is null then 1 else 0 end
            """)
    List<ReglaDescuentoMedioPago> reglaVigente(@Param("medioPagoId") Long medioPagoId,
                                               @Param("negocioId") Long negocioId,
                                               @Param("ahora") Instant ahora);
}
