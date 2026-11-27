package com.plaza_vea.plaza.vea.catalogo.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Pertenencia de un SKU a una coleccion. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "coleccion_sku")
@IdClass(ColeccionSkuId.class)
public class ColeccionSku {

    @Id
    @Column(name = "coleccion_id")
    private Long coleccionId;

    @Id
    @Column(name = "sku_id")
    private Long skuId;

    @Column(nullable = false)
    private int orden;
}
