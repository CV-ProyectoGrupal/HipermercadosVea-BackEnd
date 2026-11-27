package com.plaza_vea.plaza.vea.pedido.entidad;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Linea del pedido con el snapshot congelado del producto.
 *
 * <p>CHECK: {@code total_linea = (precio_unitario - descuento_unitario) * cantidad}.
 * Por eso el descuento unitario debe cuadrar exacto con el detalle.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "pedido_linea")
public class PedidoLinea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "grupo_id", nullable = false)
    private Long grupoId;

    @Column(name = "sku_id", nullable = false)
    private Long skuId;

    @Column(name = "codigo_snapshot", nullable = false)
    private String codigoSnapshot;

    @Column(name = "nombre_snapshot", nullable = false)
    private String nombreSnapshot;

    @Column(nullable = false)
    private int cantidad;

    @Column(name = "precio_unitario", nullable = false)
    private BigDecimal precioUnitario;

    @Column(name = "descuento_unitario", nullable = false)
    private BigDecimal descuentoUnitario = BigDecimal.ZERO;

    @Column(name = "total_linea", nullable = false)
    private BigDecimal totalLinea;
}
