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
 * Descuento desglosado de una linea, separado por via.
 *
 * <p>CHECK: al menos una referencia (promocion, cupon o medio de pago) y
 * {@code monto > 0}. La suma de los montos debe dar exactamente
 * {@code descuento_unitario * cantidad} de la linea.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "pedido_linea_descuento")
public class PedidoLineaDescuento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pedido_linea_id", nullable = false)
    private Long pedidoLineaId;

    @Column(name = "promocion_id")
    private Long promocionId;

    @Column(name = "cupon_id")
    private Long cuponId;

    @Column(name = "medio_pago_id")
    private Long medioPagoId;

    @Column(nullable = false)
    private BigDecimal monto;
}
