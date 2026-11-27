package com.plaza_vea.plaza.vea.carrito.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Linea del carrito: una por SKU (unico por carrito y SKU). */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "carrito_linea", uniqueConstraints = @UniqueConstraint(
        name = "carrito_linea_carrito_id_sku_id_key",
        columnNames = {"carrito_id", "sku_id"}))
public class CarritoLinea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "carrito_id", nullable = false)
    private Long carritoId;

    @Column(name = "sku_id", nullable = false)
    private Long skuId;

    /** Vendedor del SKU: agrupa los grupos de entrega del pedido. */
    @Column(name = "vendedor_id", nullable = false)
    private Long vendedorId;

    @Column(nullable = false)
    private int cantidad;
}
