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

import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;

/**
 * Grupo de entrega: un vendedor distinto del carrito.
 *
 * <p>Congela modalidad, tienda, direccion o punto de recojo y slot.
 * CHECK de la base: recojo exige punto_recojo_id; el resto exige direccion_texto.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "pedido_grupo_entrega")
public class PedidoGrupoEntrega {

    public static final String ESTADO_PENDIENTE = "pendiente";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pedido_id", nullable = false)
    private Long pedidoId;

    @Column(name = "vendedor_id", nullable = false)
    private Long vendedorId;

    @Column(name = "tienda_id", nullable = false)
    private Long tiendaId;

    @Enumerated(EnumType.STRING)
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.NAMED_ENUM)
    @Column(name = "modalidad", nullable = false, columnDefinition = "modalidad_entrega")
    private ModalidadEntrega modalidad;

    /** pendiente | en_preparacion | listo_para_despacho | ... | entregado | cancelado */
    @Enumerated(EnumType.STRING)
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.NAMED_ENUM)
    @Column(name = "estado", nullable = false, columnDefinition = "estado_entrega")
    private EstadoEntrega estado = EstadoEntrega.pendiente;

    @Column(name = "zona_id")
    private Long zonaId;

    @Column(name = "direccion_texto")
    private String direccionTexto;

    private BigDecimal latitud;

    private BigDecimal longitud;

    @Column(name = "punto_recojo_id")
    private Long puntoRecojoId;

    @Column(name = "slot_id")
    private Long slotId;

    @Column(name = "fecha_programada")
    private java.time.LocalDate fechaProgramada;

    @Column(name = "hora_inicio")
    private java.time.LocalTime horaInicio;

    @Column(name = "hora_fin")
    private java.time.LocalTime horaFin;

    @Column(name = "costo_envio", nullable = false)
    private BigDecimal costoEnvio = BigDecimal.ZERO;
}
