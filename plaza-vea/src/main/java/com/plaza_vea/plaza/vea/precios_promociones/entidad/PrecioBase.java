package com.plaza_vea.plaza.vea.precios_promociones.entidad;

import java.math.BigDecimal;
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
 * Precio vigente de un SKU para un negocio, con precio opcional especifico de tienda.
 *
 * <p>Ganancia: si hay precio de tienda, gana sobre el general; si hay varios
 * vigentes, el de {@code vigente_desde} mas reciente.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "precio_base")
public class PrecioBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sku_id", nullable = false)
    private Long skuId;

    @Column(name = "negocio_id", nullable = false)
    private Long negocioId;

    /** Null = precio general del negocio (no especifico de tienda). */
    @Column(name = "tienda_id")
    private Long tiendaId;

    @Column(nullable = false)
    private BigDecimal precio;

    @Column(nullable = false, length = 3)
    private String moneda = "PEN";

    @Column(name = "vigente_desde", nullable = false)
    private Instant vigenteDesde;

    /** Null = sin fecha de corte (vigente hasta que se reemplace). */
    @Column(name = "vigente_hasta")
    private Instant vigenteHasta;

    public boolean estaVigenteEn(Instant momento) {
        if (momento.isBefore(vigenteDesde)) {
            return false;
        }
        return vigenteHasta == null || momento.isBefore(vigenteHasta);
    }
}
