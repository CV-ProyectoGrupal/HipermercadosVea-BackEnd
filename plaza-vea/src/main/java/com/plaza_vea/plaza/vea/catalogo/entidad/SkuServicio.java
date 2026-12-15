package com.plaza_vea.plaza.vea.catalogo.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Relacion entre un SKU y los servicios adicionales disponibles para el. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "sku_servicio")
@IdClass(SkuServicioId.class)
public class SkuServicio {

    @Id
    @Column(name = "sku_id", nullable = false)
    private Long skuId;

    @Id
    @Column(name = "servicio_id", nullable = false)
    private Long servicioId;
}
