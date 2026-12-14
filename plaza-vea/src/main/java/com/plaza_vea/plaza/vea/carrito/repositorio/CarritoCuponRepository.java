package com.plaza_vea.plaza.vea.carrito.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.carrito.entidad.CarritoCupon;
import com.plaza_vea.plaza.vea.carrito.entidad.CarritoCuponId;

public interface CarritoCuponRepository extends JpaRepository<CarritoCupon, CarritoCuponId> {

    List<CarritoCupon> findByCarritoId(Long carritoId);

    void deleteByCarritoId(Long carritoId);
}
