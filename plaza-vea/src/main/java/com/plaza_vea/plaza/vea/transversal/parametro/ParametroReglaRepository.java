package com.plaza_vea.plaza.vea.transversal.parametro;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ParametroReglaRepository extends JpaRepository<ParametroRegla, Long> {

    /** Valor global (sin negocio) o el del negocio, preferindo el activo. */
    @Query("""
            select p from ParametroRegla p
             where p.clave = :clave
               and p.activo = true
               and (p.negocioId is null or p.negocioId = :negocioId)
             order by case when p.negocioId is null then 1 else 0 end
            """)
    Optional<ParametroRegla> buscar(@Param("clave") String clave, @Param("negocioId") Long negocioId);
}
