package com.plaza_vea.plaza.vea.organizacion.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.organizacion.entidad.Negocio;

public interface NegocioRepository extends JpaRepository<Negocio, Long> {
    List<Negocio> findByActivoTrue();
}
