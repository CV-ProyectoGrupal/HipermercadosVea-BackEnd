package com.plaza_vea.plaza.vea.stock.entidad;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Stock por SKU y tienda.
 *
 * <p>{@code cantidad_disponible} baja al reservar y sube al liberar;
 * {@code cantidad_reservada} hace lo contrario; la venta consume lo reservado.
 * Nunca se modifica leyendo y reescribiendo: siempre con UPDATE condicional.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "stock")
@IdClass(StockId.class)
public class Stock {

    @Id
    @Column(name = "sku_id")
    private Long skuId;

    @Id
    @Column(name = "tienda_id")
    private Long tiendaId;

    @Column(name = "cantidad_disponible", nullable = false)
    private int cantidadDisponible;

    @Column(name = "cantidad_reservada", nullable = false)
    private int cantidadReservada;

    @Column(name = "actualizado_en", nullable = false)
    private Instant actualizadoEn;
}
