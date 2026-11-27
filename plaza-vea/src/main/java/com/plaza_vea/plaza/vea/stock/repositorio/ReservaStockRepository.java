package com.plaza_vea.plaza.vea.stock.repositorio;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.plaza_vea.plaza.vea.stock.entidad.ReservaStock;

public interface ReservaStockRepository extends JpaRepository<ReservaStock, Long> {

    Optional<ReservaStock> findByCarritoIdAndSkuIdAndEstado(Long carritoId, Long skuId, String estado);

    List<ReservaStock> findByCarritoIdAndEstado(Long carritoId, String estado);

    List<ReservaStock> findByPedidoId(Long pedidoId);

    List<ReservaStock> findByEstado(String estado);

    /** Reservas activas ya vencidas: las que libera la tarea programada. */
    @Query("""
            select r from ReservaStock r
             where r.estado = 'activa'
               and r.expiraEn <= :ahora
            """)
    List<ReservaStock> vencidasActivas(@Param("ahora") Instant ahora);

    /**
     * Pasa a confirmada una reserva de un carrito, ligandola al pedido.
     * Devuelve 0 si la reserva no estaba activa (evita doble confirmacion).
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update ReservaStock r
               set r.estado = 'confirmada',
                   r.pedidoId = :pedidoId,
                   r.carritoId = null,
                   r.expiraEn = :expiraEn
             where r.carritoId = :carritoId
               and r.estado = 'activa'
            """)
    int confirmarDeCarrito(@Param("carritoId") Long carritoId,
                           @Param("pedidoId") Long pedidoId,
                           @Param("expiraEn") Instant expiraEn);

    /** Marca como liberada (o vencida) una reserva activa de un carrito. */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update ReservaStock r
               set r.estado = :nuevoEstado
             where r.carritoId = :carritoId
               and r.estado = 'activa'
            """)
    int marcarDeCarrito(@Param("carritoId") Long carritoId,
                        @Param("nuevoEstado") String nuevoEstado);

    /** Marca como vencida una reserva activa concreta (tarea programada). */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update ReservaStock r
               set r.estado = 'vencida'
             where r.id = :id
               and r.estado = 'activa'
            """)
    int marcarVencida(@Param("id") Long id);
}
