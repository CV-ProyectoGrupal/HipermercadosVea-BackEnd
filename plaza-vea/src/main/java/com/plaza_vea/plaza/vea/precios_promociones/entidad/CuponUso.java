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

/** Uso efectivo de un cupon, ligado a un pedido. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "cupon_uso")
public class CuponUso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cupon_id", nullable = false)
    private Long cuponId;

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @Column(name = "pedido_id", nullable = false)
    private Long pedidoId;

    @Column(name = "monto_descuento", nullable = false)
    private BigDecimal montoDescuento;

    @Column(name = "usado_en", nullable = false)
    private Instant usadoEn = Instant.now();
}
