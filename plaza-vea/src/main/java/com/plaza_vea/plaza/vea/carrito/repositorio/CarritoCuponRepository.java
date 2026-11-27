package com.plaza_vea.plaza.vea.carrito.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.carrito.entidad.CarritoCupon;

public interface CarritoCuponRepository extends JpaRepository<CarritoCupon, Long> {

    List<CarritoCupon> findByCarritoId(Long carritoId);

    void deleteByCarritoId(Long carritoId);
}
