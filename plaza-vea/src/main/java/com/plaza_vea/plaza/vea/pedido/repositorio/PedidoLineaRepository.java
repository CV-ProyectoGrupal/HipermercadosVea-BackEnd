package com.plaza_vea.plaza.vea.pedido.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.pedido.entidad.PedidoLinea;

public interface PedidoLineaRepository extends JpaRepository<PedidoLinea, Long> {

    List<PedidoLinea> findByGrupoIdIn(List<Long> grupoIds);
}
