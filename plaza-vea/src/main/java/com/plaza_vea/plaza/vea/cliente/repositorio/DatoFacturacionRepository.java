package com.plaza_vea.plaza.vea.cliente.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.cliente.entidad.DatoFacturacion;

public interface DatoFacturacionRepository extends JpaRepository<DatoFacturacion, Long> {

    List<DatoFacturacion> findByClienteIdOrderByEsPredeterminadoDescIdAsc(Long clienteId);

    Optional<DatoFacturacion> findByIdAndClienteId(Long id, Long clienteId);
}
