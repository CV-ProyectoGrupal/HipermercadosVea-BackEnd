package com.plaza_vea.plaza.vea.carrito.entidad;

import java.time.Instant;
import java.util.UUID;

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
 * Carrito de compra, de usuario identificado o anonimo.
 *
 * <p>El CHECK de la base exige que tenga cliente O token anonimo (o ambos).
 * Estado: activo | convertido | abandonado.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "carrito")
public class Carrito {

    public static final String ESTADO_ACTIVO = "activo";
    public static final String ESTADO_CONVERTIDO = "convertido";
    public static final String ESTADO_ABANDONADO = "abandonado";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Null en un carrito anonimo. */
    @Column(name = "cliente_id")
    private Long clienteId;

    /** Null en un carrito de usuario identificado. */
    @Column(name = "token_anonimo")
    private UUID tokenAnonimo;

    @Column(name = "negocio_id", nullable = false)
    private Long negocioId;

    /** Tienda resuelta a partir de la cobertura al crear el carrito. */
    @Column(name = "tienda_id")
    private Long tiendaId;

    /** Distrito elegido. */
    @Column(name = "zona_id")
    private Long zonaId;

    /** Direccion de entrega, para modalidades delivery. */
    @Column(name = "direccion_id")
    private Long direccionId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "modalidad", columnDefinition = "modalidad_entrega")
    private ModalidadEntrega modalidad;

    @Column(nullable = false)
    private String estado = ESTADO_ACTIVO;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn = Instant.now();

    @Column(name = "actualizado_en", nullable = false)
    private Instant actualizadoEn = Instant.now();

    public boolean estaActivo() {
        return ESTADO_ACTIVO.equals(estado);
    }

    public boolean esAnonimo() {
        return clienteId == null;
    }
}
