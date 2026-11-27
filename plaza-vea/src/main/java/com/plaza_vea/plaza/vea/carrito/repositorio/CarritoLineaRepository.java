package com.plaza_vea.plaza.vea.carrito.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.carrito.entidad.CarritoLinea;

public interface CarritoLineaRepository extends JpaRepository<CarritoLinea, Long> {

    List<CarritoLinea> findByCarritoIdOrderBySkuId(Long carritoId);

    Optional<CarritoLinea> findByCarritoIdAndSkuId(Long carritoId, Long skuId);

    void deleteByCarritoId(Long carritoId);
}
