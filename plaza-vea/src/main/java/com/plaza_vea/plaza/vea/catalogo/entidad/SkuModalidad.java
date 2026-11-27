package com.plaza_vea.plaza.vea.catalogo.entidad;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;

/**
 * Restriccion de modalidad por SKU.
 *
 * <p>Una fila con {@code permitido = false} BLOQUEA esa modalidad para el SKU.
 * Si no existe fila para la modalidad, se permite por defecto.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "sku_modalidad")
@IdClass(SkuModalidadId.class)
public class SkuModalidad {

    @Id
    @Column(name = "sku_id")
    private Long skuId;

    @Id
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "modalidad", columnDefinition = "modalidad_entrega")
    private ModalidadEntrega modalidad;

    @Column(nullable = false)
    private boolean permitido;
}
