package com.plaza_vea.plaza.vea.pedido.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.pedido.entidad.CodigoRecojo;

public interface CodigoRecojoRepository extends JpaRepository<CodigoRecojo, Long> {

    List<CodigoRecojo> findByGrupoIdInOrderByGeneradoEnDesc(List<Long> grupoIds);
}
