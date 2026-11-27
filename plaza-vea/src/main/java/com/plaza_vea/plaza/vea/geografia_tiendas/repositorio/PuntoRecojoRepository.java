package com.plaza_vea.plaza.vea.geografia_tiendas.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.PuntoRecojo;

public interface PuntoRecojoRepository extends JpaRepository<PuntoRecojo, Long> {

    List<PuntoRecojo> findByTiendaIdAndActivoTrueOrderByNombre(Long tiendaId);
}
