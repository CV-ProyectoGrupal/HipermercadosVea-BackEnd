package com.plaza_vea.plaza.vea.precios_promociones.repositorio;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.plaza_vea.plaza.vea.precios_promociones.entidad.Cupon;

public interface CuponRepository extends JpaRepository<Cupon, Long> {

    Optional<Cupon> findByCodigoIgnoreCase(String codigo);

    /** Usos totales efectivos de un cupon. */
    @Query("select count(u) from CuponUso u where u.cuponId = :cuponId")
    long contarUsos(@Param("cuponId") Long cuponId);

    /** Usos de un cupon por un cliente concreto. */
    @Query("select count(u) from CuponUso u where u.cuponId = :cuponId and u.clienteId = :clienteId")
    long contarUsosDeCliente(@Param("cuponId") Long cuponId, @Param("clienteId") Long clienteId);
}
