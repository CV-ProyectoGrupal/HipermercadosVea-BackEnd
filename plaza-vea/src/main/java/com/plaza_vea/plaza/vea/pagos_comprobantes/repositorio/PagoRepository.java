package com.plaza_vea.plaza.vea.pagos_comprobantes.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.pagos_comprobantes.entidad.Pago;

public interface PagoRepository extends JpaRepository<Pago, Long> {

    Optional<Pago> findByPedidoId(Long pedidoId);

    List<Pago> findByPedidoIdIn(List<Long> pedidoIds);
}
