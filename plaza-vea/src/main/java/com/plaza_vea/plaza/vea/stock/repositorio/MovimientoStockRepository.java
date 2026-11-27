package com.plaza_vea.plaza.vea.stock.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;

import com.plaza_vea.plaza.vea.stock.entidad.MovimientoStock;

public interface MovimientoStockRepository extends JpaRepository<MovimientoStock, Long> {
}
