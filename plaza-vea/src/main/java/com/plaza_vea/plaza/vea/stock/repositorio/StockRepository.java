package com.plaza_vea.plaza.vea.stock.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.plaza_vea.plaza.vea.stock.entidad.Stock;
import com.plaza_vea.plaza.vea.stock.entidad.StockId;

/**
 * Acceso a stock.
 *
 * <p>TODOS los cambios pasan por UPDATE condicional en la base: nunca se lee,
 * se calcula y se vuelve a escribir. Asi dos compradores simultaneos no pueden
 * llevarse la ultima unidad: el WHERE decide si hay cupo, no la aplicacion.
 */
public interface StockRepository extends JpaRepository<Stock, StockId> {

    Optional<Stock> findBySkuIdAndTiendaId(Long skuId, Long tiendaId);

    List<Stock> findByTiendaIdAndSkuIdIn(Long tiendaId, List<Long> skuIds);

    /**
     * Unidades vendibles en la tienda.
     *
     * <p>OJO: es {@code cantidadDisponible} directamente, NO
     * {@code disponible - reservada}. Al reservar baja {@code disponible} Y sube
     * {@code reservada}, de modo que restarlas descontaria dos veces. La venta
     * solo baja {@code reservada} porque el disponible ya bajo al reservar.
     * Verificado contra los datos de ejemplo: sku 4 entra 5, reserva 1, vende 1
     * y queda con disponible 4 y reservada 0.
     */
    @Query("""
            select coalesce(sum(s.cantidadDisponible), 0)
              from Stock s
             where s.skuId = :skuId and s.tiendaId = :tiendaId
            """)
    int libreEn(@Param("skuId") Long skuId, @Param("tiendaId") Long tiendaId);

    /**
     * Reserva de forma atomica: baja lo disponible y sube lo reservado SOLO si
     * todavia queda suficiente. Devuelve 0 si no hay stock suficiente.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Stock s
               set s.cantidadDisponible = s.cantidadDisponible - :cantidad,
                   s.cantidadReservada = s.cantidadReservada + :cantidad,
                   s.actualizadoEn = CURRENT_TIMESTAMP
             where s.skuId = :skuId
               and s.tiendaId = :tiendaId
               and s.cantidadDisponible >= :cantidad
            """)
    int reservar(@Param("skuId") Long skuId,
                 @Param("tiendaId") Long tiendaId,
                 @Param("cantidad") int cantidad);

    /**
     * Libera una reserva: sube lo disponible y baja lo reservado. Solo actua si
     * lo reservado aun cubre la cantidad (evita negativos por carreras).
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Stock s
               set s.cantidadDisponible = s.cantidadDisponible + :cantidad,
                   s.cantidadReservada = s.cantidadReservada - :cantidad,
                   s.actualizadoEn = CURRENT_TIMESTAMP
             where s.skuId = :skuId
               and s.tiendaId = :tiendaId
               and s.cantidadReservada >= :cantidad
            """)
    int liberar(@Param("skuId") Long skuId,
                @Param("tiendaId") Long tiendaId,
                @Param("cantidad") int cantidad);

    /**
     * Venta: consume lo reservado sin tocar lo disponible (baja solo la
     * cantidad reservada), tambien condicionado a que exista reserva.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Stock s
               set s.cantidadReservada = s.cantidadReservada - :cantidad,
                   s.actualizadoEn = CURRENT_TIMESTAMP
             where s.skuId = :skuId
               and s.tiendaId = :tiendaId
               and s.cantidadReservada >= :cantidad
            """)
    int consumirReserva(@Param("skuId") Long skuId,
                        @Param("tiendaId") Long tiendaId,
                        @Param("cantidad") int cantidad);
}
