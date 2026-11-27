package com.plaza_vea.plaza.vea.pedido.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.pedido.entidad.PedidoEstadoHistorial;

public interface PedidoEstadoHistorialRepository extends JpaRepository<PedidoEstadoHistorial, Long> {

    List<PedidoEstadoHistorial> findByPedidoIdOrderByCreadoEnAsc(Long pedidoId);
}
