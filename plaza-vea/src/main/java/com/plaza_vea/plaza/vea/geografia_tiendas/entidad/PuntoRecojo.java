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

/** Punto de recojo fisico asociado a una tienda. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "punto_recojo")
public class PuntoRecojo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tienda_id", nullable = false)
    private Long tiendaId;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String direccion;

    private BigDecimal latitud;

    private BigDecimal longitud;

    @Column(nullable = false)
    private boolean activo;
}
