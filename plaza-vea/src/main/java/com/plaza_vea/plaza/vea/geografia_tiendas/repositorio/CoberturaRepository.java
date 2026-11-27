package com.plaza_vea.plaza.vea.geografia_tiendas.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.Cobertura;
import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;

public interface CoberturaRepository extends JpaRepository<Cobertura, Long> {

    List<Cobertura> findByZonaIdAndNegocioIdAndActivaTrue(Long zonaId, Long negocioId);

    @Query("""
            select c from Cobertura c
             where c.zonaId = :zonaId
               and c.negocioId = :negocioId
               and c.modalidad = :modalidad
               and c.activa = true
            """)
    List<Cobertura> buscarCobertura(@Param("zonaId") Long zonaId,
                                    @Param("negocioId") Long negocioId,
                                    @Param("modalidad") ModalidadEntrega modalidad);

    @Query("""
            select distinct c.modalidad from Cobertura c
             where c.zonaId = :zonaId
               and c.negocioId = :negocioId
               and c.activa = true
             order by c.modalidad
            """)
    List<ModalidadEntrega> modalidadesCubiertas(@Param("zonaId") Long zonaId,
                                                @Param("negocioId") Long negocioId);
}
