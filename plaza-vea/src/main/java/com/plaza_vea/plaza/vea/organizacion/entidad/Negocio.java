package com.plaza_vea.plaza.vea.organizacion.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Negocio comercial: Supermercado, Electro o Makro. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "negocio")
public class Negocio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String codigo;

    @Column(nullable = false)
    private String nombre;

    /** retail | mayorista */
    @Column(nullable = false)
    private String tipo;

    @Column(nullable = false)
    private boolean activo;
}
