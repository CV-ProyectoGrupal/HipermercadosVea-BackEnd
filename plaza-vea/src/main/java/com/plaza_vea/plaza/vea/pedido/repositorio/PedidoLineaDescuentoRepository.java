package com.plaza_vea.plaza.vea.pedido.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.pedido.entidad.PedidoLineaDescuento;

public interface PedidoLineaDescuentoRepository extends JpaRepository<PedidoLineaDescuento, Long> {

    List<PedidoLineaDescuento> findByPedidoLineaIdIn(List<Long> lineaIds);
}
