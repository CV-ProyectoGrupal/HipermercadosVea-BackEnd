package com.plaza_vea.plaza.vea.cliente.repositorio;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.cliente.entidad.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByAuthUserId(UUID authUserId);

    Optional<Cliente> findByEmailIgnoreCase(String email);
}
