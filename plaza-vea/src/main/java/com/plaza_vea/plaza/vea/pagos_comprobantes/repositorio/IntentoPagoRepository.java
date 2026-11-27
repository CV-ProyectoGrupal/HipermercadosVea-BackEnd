package com.plaza_vea.plaza.vea.pagos_comprobantes.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.pagos_comprobantes.entidad.IntentoPago;

public interface IntentoPagoRepository extends JpaRepository<IntentoPago, Long> {

    List<IntentoPago> findByPagoIdOrderByCreadoEnAsc(Long pagoId);
}
