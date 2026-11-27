package com.plaza_vea.plaza.vea.organizacion.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.organizacion.entidad.Vendedor;

public interface VendedorRepository extends JpaRepository<Vendedor, Long> {

    List<Vendedor> findByActivoTrue();
}
