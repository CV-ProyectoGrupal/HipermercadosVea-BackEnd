package com.plaza_vea.plaza.vea.pedido.repositorio;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.plaza_vea.plaza.vea.pedido.entidad.EstadoPedido;
import com.plaza_vea.plaza.vea.pedido.entidad.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    Optional<Pedido> findByNumero(String numero);

    /** Pedidos de un cliente, mas recientes primero. */
    Page<Pedido> findByClienteIdOrderByCreadoEnDesc(Long clienteId, Pageable pageable);

    /**
     * Cambio de estado condicionado: solo si esta en el estado esperado.
     * Devuelve 0 si el pedido cambio de estado entre la lectura y la escritura.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Pedido p
               set p.estado = :nuevoEstado,
                   p.actualizadoEn = CURRENT_TIMESTAMP
             where p.id = :id
               and p.estado = :estadoEsperado
            """)
    int cambiarEstado(@Param("id") Long id,
                      @Param("estadoEsperado") EstadoPedido estadoEsperado,
                      @Param("nuevoEstado") EstadoPedido nuevoEstado);
}
