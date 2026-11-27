package com.plaza_vea.plaza.vea.geografia_tiendas.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.Tienda;

public interface TiendaRepository extends JpaRepository<Tienda, Long> {

    List<Tienda> findByActivaTrueOrderByNombre();

    Optional<Tienda> findByCodigoAndActivaTrue(String codigo);

    /** Tiendas activas que atienden un negocio y estan en una zona dada (via cobertura). */
    @Query("""
            select distinct t from Tienda t
              join Cobertura c on c.tiendaId = t.id
             where t.activa = true
               and c.zonaId = :zonaId
               and c.negocioId = :negocioId
               and c.activa = true
             order by t.nombre
            """)
    List<Tienda> tiendasCubiertas(@Param("zonaId") Long zonaId, @Param("negocioId") Long negocioId);
}
