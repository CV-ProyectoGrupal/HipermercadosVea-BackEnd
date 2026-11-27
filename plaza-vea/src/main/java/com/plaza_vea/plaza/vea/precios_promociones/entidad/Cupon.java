package com.plaza_vea.plaza.vea.precios_promociones.entidad;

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
 * Cupon de descuento ligado a una promocion.
 *
 * <p>Validar: activo, vigente, no superar usos maximos ni usos por cliente,
 * y monto minimo. Su promocion se aplica SOLO si el cupon esta en el carrito.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "cupon")
public class Cupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String codigo;

    @Column(name = "promocion_id", nullable = false)
    private Long promocionId;

    /** Null = sin limite de usos totales. */
    @Column(name = "usos_max")
    private Integer usosMax;

    @Column(name = "usos_max_por_cliente", nullable = false)
    private int usosMaxPorCliente;

    @Column(name = "monto_minimo", nullable = false)
    private java.math.BigDecimal montoMinimo;

    @Column(name = "inicia_en", nullable = false)
    private Instant iniciaEn;

    @Column(name = "termina_en", nullable = false)
    private Instant terminaEn;

    @Column(nullable = false)
    private boolean activo;

    public boolean estaVigenteEn(Instant momento) {
        return activo && !momento.isBefore(iniciaEn) && momento.isBefore(terminaEn);
    }
}
