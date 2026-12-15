package com.plaza_vea.plaza.vea.catalogo.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.catalogo.entidad.ServicioAdicional;

public interface ServicioAdicionalRepository extends JpaRepository<ServicioAdicional, Long> {

    List<ServicioAdicional> findByIdInAndActivoTrueOrderByIdAsc(List<Long> ids);
}
