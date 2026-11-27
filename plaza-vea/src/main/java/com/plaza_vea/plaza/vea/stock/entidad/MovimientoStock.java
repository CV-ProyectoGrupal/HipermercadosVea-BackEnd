package com.plaza_vea.plaza.vea.stock.entidad;

import java.time.Instant;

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
 * Historial de movimientos de stock: cada cambio de {@code stock} deja una fila.
 *
 * <p>Tipos validados por CHECK en la base: entrada, salida, ajuste, reserva,
 * liberacion, venta, devolucion. La cantidad nunca es cero.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "movimiento_stock")
public class MovimientoStock {

    public static final String TIPO_ENTRADA = "entrada";
    public static final String TIPO_SALIDA = "salida";
    public static final String TIPO_AJUSTE = "ajuste";
    public static final String TIPO_RESERVA = "reserva";
    public static final String TIPO_LIBERACION = "liberacion";
    public static final String TIPO_VENTA = "venta";
    public static final String TIPO_DEVOLUCION = "devolucion";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sku_id", nullable = false)
    private Long skuId;

    @Column(name = "tienda_id", nullable = false)
    private Long tiendaId;

    /** entrada | salida | ajuste | reserva | liberacion | venta | devolucion */
    @Column(nullable = false)
    private String tipo;

    /** Siempre distinta de cero; negativa solo si el tipo lo permite. */
    @Column(nullable = false)
    private int cantidad;

    /** carrito | pedido | carga_inicial | ajuste... */
    @Column(name = "referencia_tipo")
    private String referenciaTipo;

    @Column(name = "referencia_id")
    private Long referenciaId;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn = Instant.now();
}
