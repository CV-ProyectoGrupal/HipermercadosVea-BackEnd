package com.plaza_vea.plaza.vea.catalogo.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Marca de producto. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "marca")
public class Marca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** citext en la base: no distingue mayusculas de minusculas. */
    @Column(nullable = false, unique = true)
    private String nombre;

    @Column(unique = true)
    private String slug;

    @Column(name = "es_propia", nullable = false)
    private boolean esPropia;

    @Column(name = "logo_url")
    private String logoUrl;
}
