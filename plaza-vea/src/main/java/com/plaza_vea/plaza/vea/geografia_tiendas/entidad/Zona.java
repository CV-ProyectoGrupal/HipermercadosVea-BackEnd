package com.plaza_vea.plaza.vea.geografia_tiendas.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Zona geografica: departamento, provincia o distrito. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "zona")
public class Zona {

    public static final String NIVEL_DEPARTAMENTO = "departamento";
    public static final String NIVEL_PROVINCIA = "provincia";
    public static final String NIVEL_DISTRITO = "distrito";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 6)
    private String ubigeo;

    @Column(nullable = false)
    private String nombre;

    /** departamento | provincia | distrito */
    @Column(nullable = false)
    private String nivel;

    @Column(name = "padre_id")
    private Long padreId;
}
