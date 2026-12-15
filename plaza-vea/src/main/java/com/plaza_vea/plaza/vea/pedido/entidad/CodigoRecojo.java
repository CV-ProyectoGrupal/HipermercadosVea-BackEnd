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

/** Codigo de retiro en tienda asociado a un grupo de entrega. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "codigo_recojo")
public class CodigoRecojo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "grupo_id", nullable = false)
    private Long grupoId;

    @Column(nullable = false)
    private String codigo;

    @Column(name = "generado_en", nullable = false)
    private Instant generadoEn;

    @Column(name = "vence_en", nullable = false)
    private Instant venceEn;

    @Column(name = "usado_en")
    private Instant usadoEn;
}
