package com.plaza_vea.plaza.vea.geografia_tiendas.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.Zona;

public interface ZonaRepository extends JpaRepository<Zona, Long> {

    List<Zona> findByNivelAndPadreIdIsNullOrderByNombre(String nivel);

    List<Zona> findByNivelAndPadreIdOrderByNombre(String nivel, Long padreId);

    List<Zona> findByNivelOrderByNombre(String nivel);

    Optional<Zona> findByIdAndNivel(Long id, String nivel);

    /** Descendientes de una zona (hijos, nietos...). Usado para bajar de provincia a distrito. */
    @Query(value = """
            with recursive arbol as (
                select id, padre_id from zona where id = :raiz
                union all
                select z.id, z.padre_id from zona z join arbol a on z.padre_id = a.id
            )
            select id from arbol where id <> :raiz
            """, nativeQuery = true)
    List<Long> idsDescendientes(@Param("raiz") Long raiz);
}
