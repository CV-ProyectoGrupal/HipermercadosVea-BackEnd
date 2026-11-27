package com.plaza_vea.plaza.vea.precios_promociones.entidad;

import java.math.BigDecimal;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Condicion de una promocion: monto_minimo, cantidad_minima, medio_pago,
 * modalidad o primera_compra.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "promocion_condicion")
public class PromocionCondicion {

    public static final String MONTO_MINIMO = "monto_minimo";
    public static final String CANTIDAD_MINIMA = "cantidad_minima";
    public static final String MEDIO_PAGO = "medio_pago";
    public static final String MODALIDAD = "modalidad";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "promocion_id", nullable = false)
    private Long promocionId;

    /** monto_minimo | cantidad_minima | medio_pago | modalidad | primera_compra */
    @Column(nullable = false)
    private String tipo;

    @Column(name = "valor_numerico")
    private BigDecimal valorNumerico;

    @Column(name = "medio_pago_id")
    private Long medioPagoId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "modalidad", columnDefinition = "modalidad_entrega")
    private ModalidadEntrega modalidad;
}
