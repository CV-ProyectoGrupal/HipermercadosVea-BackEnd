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
 * Regla de descuento por medio de pago: porcentaje con tope opcional.
 *
 * <p>Se aplica sobre el precio que quedo despues de la promocion y del cupon.
 * Si tiene tope, el total descontado por esta via no lo supera.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "regla_descuento_medio_pago")
public class ReglaDescuentoMedioPago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "medio_pago_id", nullable = false)
    private Long medioPagoId;

    /** Null = aplica a todos los negocios. */
    @Column(name = "negocio_id")
    private Long negocioId;

    /** 0 a 100. */
    @Column(nullable = false)
    private BigDecimal porcentaje;

    /** Null = sin tope. */
    @Column(name = "tope_monto")
    private BigDecimal topeMonto;

    @Column(name = "inicia_en", nullable = false)
    private Instant iniciaEn;

    @Column(name = "termina_en", nullable = false)
    private Instant terminaEn;

    @Column(nullable = false)
    private boolean activa;

    public boolean estaVigenteEn(Instant momento) {
        return activa && !momento.isBefore(iniciaEn) && momento.isBefore(terminaEn);
    }
}
