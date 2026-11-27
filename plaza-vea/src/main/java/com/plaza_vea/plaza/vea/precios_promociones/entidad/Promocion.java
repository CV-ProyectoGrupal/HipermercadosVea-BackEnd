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
 * Promocion automatica.
 *
 * <p>Tipos: {@code descuento_monto}, {@code descuento_porcentaje}, {@code pack}
 * y {@code n_por_m}. Estos dos ultimos se ignoran por ahora.
 *
 * <p>IMPORTANTE: si la promocion esta ligada a algun cupon, NO se aplica sola;
 * solo entra cuando ese cupon esta en el carrito.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "promocion")
public class Promocion {

    public static final String TIPO_DESCUENTO_MONTO = "descuento_monto";
    public static final String TIPO_DESCUENTO_PORCENTAJE = "descuento_porcentaje";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String codigo;

    @Column(nullable = false)
    private String nombre;

    /** descuento_monto | descuento_porcentaje | pack | n_por_m */
    @Column(nullable = false)
    private String tipo;

    /** Monto fijo o porcentaje, segun el tipo. */
    @Column(nullable = false)
    private BigDecimal valor;

    /** Null = aplica a todos los negocios. */
    @Column(name = "negocio_id")
    private Long negocioId;

    @Column(name = "inicia_en", nullable = false)
    private Instant iniciaEn;

    @Column(name = "termina_en", nullable = false)
    private Instant terminaEn;

    @Column(name = "muestra_cuenta_regresiva", nullable = false)
    private boolean muestraCuentaRegresiva;

    /** Mayor prioridad gana; en empate, gana la de mayor descuento. */
    @Column(nullable = false)
    private int prioridad;

    @Column(nullable = false)
    private boolean acumulable;

    @Column(nullable = false)
    private boolean activa;

    public boolean estaVigenteEn(Instant momento) {
        return activa && !momento.isBefore(iniciaEn) && momento.isBefore(terminaEn);
    }

    public boolean esDeTipoSoportado() {
        return TIPO_DESCUENTO_MONTO.equals(tipo) || TIPO_DESCUENTO_PORCENTAJE.equals(tipo);
    }
}
