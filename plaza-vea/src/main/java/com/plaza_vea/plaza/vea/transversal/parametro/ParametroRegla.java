package com.plaza_vea.plaza.vea.transversal.parametro;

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
 * Parametro de regla de negocio (express_max_items, reserva_stock_minutos...).
 *
 * <p>Los valores se leen de la base, nunca estan codificados en Java.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "parametro_regla")
public class ParametroRegla {

    public static final String EXPRESS_MAX_ITEMS = "express_max_items";
    public static final String RESERVA_STOCK_MINUTOS = "reserva_stock_minutos";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String clave;

    /** Siempre texto en la base; el servicio lo convierte. */
    @Column(nullable = false)
    private String valor;

    private String descripcion;

    /** Null = aplica a todos los negocios. */
    @Column(name = "negocio_id")
    private Long negocioId;

    @Column(nullable = false)
    private boolean activo;
}
