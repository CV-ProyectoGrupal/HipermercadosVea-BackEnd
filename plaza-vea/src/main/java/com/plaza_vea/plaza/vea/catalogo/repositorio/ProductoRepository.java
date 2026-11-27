package com.plaza_vea.plaza.vea.catalogo.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.plaza_vea.plaza.vea.catalogo.entidad.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    Optional<Producto> findBySlugAndActivoTrue(String slug);

    /**
     * Listado filtrable del catalogo. Los parametros llegan ya resueltos
     * (categorias de la rama, ids de coleccion...) y cada uno es opcional.
     *
     * <p>El patron de busqueda se construye en Java y se envia como un unico
     * parametro tipado: concatenar el parametro dentro de la consulta hace que
     * PostgreSQL infiera {@code bytea} y falle con {@code lower(bytea)}.
     */
    @Query("""
            select distinct p from Producto p
             where p.activo = true
               and exists (
                       select 1 from PrecioBase pb
                        where pb.skuId in (select s.id from Sku s where s.productoId = p.id)
                          and pb.negocioId = :negocioId)
               and (:categorias is null or p.categoriaId in :categorias)
               and (:marcaId is null or p.marcaId = :marcaId)
               and (:patron is null or lower(p.nombre) like :patron
                                     or lower(p.slug) like :patron
                                     or lower(coalesce(p.descripcion, '')) like :patron)
               and (:coleccionId is null or exists (
                       select 1 from ColeccionSku cs
                        where cs.coleccionId = :coleccionId
                          and cs.skuId in (select s.id from Sku s where s.productoId = p.id)))
             order by p.nombre
            """)
    List<Producto> listar(@Param("negocioId") Long negocioId,
                          @Param("categorias") List<Long> categorias,
                          @Param("marcaId") Long marcaId,
                          @Param("patron") String patron,
                          @Param("coleccionId") Long coleccionId);

    List<Producto> findByCategoriaIdInAndActivoTrue(List<Long> categoriaIds);
}
