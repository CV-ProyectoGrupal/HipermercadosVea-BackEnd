package com.plaza_vea.plaza.vea.cliente.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.cliente.entidad.DireccionCliente;

public interface DireccionClienteRepository extends JpaRepository<DireccionCliente, Long> {

    List<DireccionCliente> findByClienteIdAndActivaTrueOrderByEsPredeterminadaDesc(Long clienteId);

    Optional<DireccionCliente> findByIdAndClienteIdAndActivaTrue(Long id, Long clienteId);

    boolean existsByIdAndActivaTrue(Long id);
}
