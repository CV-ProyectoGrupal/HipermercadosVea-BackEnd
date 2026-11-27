package com.plaza_vea.plaza.vea.carrito.repositorio;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.carrito.entidad.Carrito;

public interface CarritoRepository extends JpaRepository<Carrito, Long> {

    Optional<Carrito> findByTokenAnonimo(java.util.UUID tokenAnonimo);

    Optional<Carrito> findByIdAndEstado(Long id, String estado);
}
