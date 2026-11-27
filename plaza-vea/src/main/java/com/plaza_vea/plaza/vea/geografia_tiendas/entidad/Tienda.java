package com.plaza_vea.plaza.vea.geografia_tiendas.entidad;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Tienda fisica. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "tienda")
public class Tienda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "empresa_id", nullable = false)
    private Long empresaId;

    @Column(name = "zona_id", nullable = false)
    private Long zonaId;

    @Column(nullable = false, unique = true)
    private String codigo;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String direccion;

    private BigDecimal latitud;

    private BigDecimal longitud;

    @Column(name = "admite_recojo", nullable = false)
    private boolean admiteRecojo;

    @Column(name = "admite_delivery", nullable = false)
    private boolean admiteDelivery;

    @Column(nullable = false)
    private boolean activa;
}
