package com.plaza_vea.plaza.vea.precios_promociones.entidad;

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

/** Plan de cuotas disponible para un medio de pago. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "plan_cuotas")
public class PlanCuotas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "medio_pago_id", nullable = false)
    private Long medioPagoId;

    @Column(name = "numero_cuotas", nullable = false)
    private short numeroCuotas;

    @Column(name = "tasa_mensual", nullable = false)
    private BigDecimal tasaMensual;

    @Column(name = "monto_minimo", nullable = false)
    private BigDecimal montoMinimo;

    @Column(nullable = false)
    private boolean activo;
}
