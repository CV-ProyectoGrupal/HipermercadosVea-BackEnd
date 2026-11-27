package com.plaza_vea.plaza.vea.precios_promociones.entidad;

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
 * Alcance de una promocion: exactamente uno de sku, categoria, marca o coleccion
 * (lo exige el CHECK de la base). La categoria incluye sus descendientes.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "promocion_alcance")
public class PromocionAlcance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "promocion_id", nullable = false)
    private Long promocionId;

    @Column(name = "sku_id")
    private Long skuId;

    @Column(name = "categoria_id")
    private Long categoriaId;

    @Column(name = "marca_id")
    private Long marcaId;

    @Column(name = "coleccion_id")
    private Long coleccionId;
}
