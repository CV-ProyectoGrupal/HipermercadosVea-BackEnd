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
 * Reserva de stock con vencimiento, ligada a un carrito o a un pedido.
 *
 * <p>Estados validados por CHECK: activa, confirmada, liberada, vencida.
 * Exactamente uno de carrito o pedido debe estar presente (CHECK de la base).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "reserva_stock")
public class ReservaStock {

    public static final String ESTADO_ACTIVA = "activa";
    public static final String ESTADO_CONFIRMADA = "confirmada";
    public static final String ESTADO_LIBERADA = "liberada";
    public static final String ESTADO_VENCIDA = "vencida";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sku_id", nullable = false)
    private Long skuId;

    @Column(name = "tienda_id", nullable = false)
    private Long tiendaId;

    @Column(nullable = false)
    private int cantidad;

    @Column(name = "carrito_id")
    private Long carritoId;

    @Column(name = "pedido_id")
    private Long pedidoId;

    @Column(name = "expira_en", nullable = false)
    private Instant expiraEn;

    /** activa | confirmada | liberada | vencida */
    @Column(nullable = false)
    private String estado = ESTADO_ACTIVA;

    public boolean estaActiva() {
        return ESTADO_ACTIVA.equals(estado);
    }

    public boolean vencidaEn(Instant momento) {
        return estaActiva() && !momento.isBefore(expiraEn);
    }
}
