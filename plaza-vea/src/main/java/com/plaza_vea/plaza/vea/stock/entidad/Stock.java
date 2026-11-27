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
 * <p>Convencion (verificada contra los datos de ejemplo de la base):
 * <ul>
 *   <li>{@code cantidadDisponible} = unidades vendibles. Baja al reservar y
 *       sube al liberar.</li>
 *   <li>{@code cantidadReservada} = unidades comprometidas. Sube al reservar,
 *       baja al liberar y al vender.</li>
 *   <li>La venta NO toca el disponible: ya bajo al reservar.</li>
 * </ul>
 *
 * <p>Por eso lo vendible es {@code cantidadDisponible}, no
 * {@code disponible - reservada} (eso descontaria dos veces).
 *
 * <p>Nunca se modifica leyendo y reescribiendo: siempre con UPDATE condicional.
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
