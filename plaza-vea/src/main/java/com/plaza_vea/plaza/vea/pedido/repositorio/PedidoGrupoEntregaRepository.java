package com.plaza_vea.plaza.vea.pedido.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.pedido.entidad.PedidoGrupoEntrega;

public interface PedidoGrupoEntregaRepository extends JpaRepository<PedidoGrupoEntrega, Long> {

    List<PedidoGrupoEntrega> findByPedidoId(Long pedidoId);
}
