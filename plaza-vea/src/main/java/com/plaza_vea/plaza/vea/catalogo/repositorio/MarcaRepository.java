package com.plaza_vea.plaza.vea.catalogo.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.catalogo.entidad.Marca;

/** {@code marca} no tiene columna {@code activa}: todas las marcas son consultables. */
public interface MarcaRepository extends JpaRepository<Marca, Long> {

    @Override
    List<Marca> findAll();

    List<Marca> findAllByOrderByNombre();
}
