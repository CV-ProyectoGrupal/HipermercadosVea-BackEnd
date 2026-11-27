package com.plaza_vea.plaza.vea.geografia_tiendas.entidad;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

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

/** Cobertura activa de una tienda para una zona, negocio y modalidad. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "cobertura")
public class Cobertura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tienda_id", nullable = false)
    private Long tiendaId;

    @Column(name = "zona_id", nullable = false)
    private Long zonaId;

    @Column(name = "negocio_id", nullable = false)
    private Long negocioId;

    /**
     * Enum de PostgreSQL {@code modalidad_entrega}. NAMED_ENUM hace que el parametro
     * viaje con el OID del enum (no como varchar) y STRING escribe el nombre de la
     * constante, que aqui coincide exactamente con el valor de la base.
     */
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "modalidad", nullable = false, columnDefinition = "modalidad_entrega")
    private ModalidadEntrega modalidad;

    @Column(nullable = false)
    private boolean activa;
}
