package com.plaza_vea.plaza.vea.catalogo.entidad;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Unidad vendible de un producto: la que tiene stock, precio y modalidades. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "sku")
public class Sku {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "producto_id", nullable = false)
    private Long productoId;

    @Column(nullable = false, unique = true)
    private String codigo;

    @Column(unique = true)
    private String ean;

    private String variante;

    @Column(name = "peso_g")
    private Integer pesoG;

    /** Volumen en cm3: base del calculo de tarifa de envio. */
    @Column(name = "volumen_cm3")
    private Integer volumenCm3;

    @Column(name = "es_perecible", nullable = false)
    private boolean esPerecible;

    @Column(name = "requiere_mayor_edad", nullable = false)
    private boolean requiereMayorEdad;

    @Column(name = "es_voluminoso", nullable = false)
    private boolean esVoluminoso;

    /** Lista de URLs de imagen en JSON. */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private String imagenes = "[]";

    @Column(nullable = false)
    private boolean activo;
}
