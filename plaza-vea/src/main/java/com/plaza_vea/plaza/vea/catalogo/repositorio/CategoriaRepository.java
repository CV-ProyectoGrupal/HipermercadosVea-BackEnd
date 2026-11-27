package com.plaza_vea.plaza.vea.catalogo.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.plaza_vea.plaza.vea.catalogo.entidad.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    List<Categoria> findByActivaTrueOrderByOrdenAscNombreAsc();

    Optional<Categoria> findBySlugAndActivaTrue(String slug);

    /** Toda la rama de una categoria: ella, sus hijas, nietas... (la incluye). */
    @Query(value = """
            with recursive arbol as (
                select id, padre_id from categoria where id = :raiz
                union all
                select c.id, c.padre_id from categoria c join arbol a on c.padre_id = a.id
            )
            select id from arbol
            """, nativeQuery = true)
    List<Long> idsRama(@Param("raiz") Long raiz);
}
