package com.plaza_vea.plaza.vea.pedido.entidad;

import java.math.BigDecimal;
import java.time.Instant;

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
 * Pedido: congela precios, descuentos, envio y datos del cliente.
 *
 * <p>CHECK de la base: {@code total = subtotal - descuento_total + envio_total}.
 * El numero es unico y legible (prefijo PV, fecha y sufijo).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "pedido")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String numero;

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @Column(name = "negocio_id", nullable = false)
    private Long negocioId;

    @Column(name = "empresa_id", nullable = false)
    private Long empresaId;

    @Column(name = "carrito_id")
    private Long carritoId;

    @Enumerated(EnumType.STRING)
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.NAMED_ENUM)
    @Column(name = "estado", nullable = false, columnDefinition = "estado_pedido")
    private EstadoPedido estado = EstadoPedido.creado;

    @Column(nullable = false)
    private BigDecimal subtotal;

    @Column(name = "descuento_total", nullable = false)
    private BigDecimal descuentoTotal = BigDecimal.ZERO;

    @Column(name = "envio_total", nullable = false)
    private BigDecimal envioTotal = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal total;

    @Column(nullable = false, length = 3)
    private String moneda = "PEN";

    @Column(name = "cliente_email", nullable = false)
    private String clienteEmail;

    @Column(name = "cliente_nombre")
    private String clienteNombre;

    @Column(name = "cliente_documento")
    private String clienteDocumento;

    @Column(name = "cliente_telefono")
    private String clienteTelefono;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn = Instant.now();

    @Column(name = "actualizado_en", nullable = false)
    private Instant actualizadoEn = Instant.now();
}
