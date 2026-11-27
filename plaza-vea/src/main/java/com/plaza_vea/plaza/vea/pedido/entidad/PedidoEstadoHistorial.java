package com.plaza_vea.plaza.vea.pedido.entidad;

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

/** Historial de cambios de estado del pedido. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "pedido_estado_historial")
public class PedidoEstadoHistorial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pedido_id", nullable = false)
    private Long pedidoId;

    /** Null si el cambio es del pedido completo y no de un grupo. */
    @Column(name = "grupo_id")
    private Long grupoId;

    @Column(name = "estado_anterior")
    private String estadoAnterior;

    @Column(name = "estado_nuevo", nullable = false)
    private String estadoNuevo;

    private String comentario;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn = Instant.now();
}
