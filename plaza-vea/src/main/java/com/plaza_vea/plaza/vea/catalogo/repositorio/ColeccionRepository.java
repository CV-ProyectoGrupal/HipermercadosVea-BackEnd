package com.plaza_vea.plaza.vea.catalogo.repositorio;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.catalogo.entidad.Coleccion;

public interface ColeccionRepository extends JpaRepository<Coleccion, Long> {

    Optional<Coleccion> findByCodigoIgnoreCaseAndActivaTrue(String codigo);
}
