package com.plaza_vea.plaza.vea.catalogo.entidad;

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

/** Servicio adicional aplicable a un SKU (garantia extendida, instalacion...). */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "servicio_adicional")
public class ServicioAdicional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String tipo;

    @Column(name = "porcentaje_sobre_precio", nullable = false)
    private BigDecimal porcentajeSobrePrecio;

    @Column(name = "meses_vigencia")
    private Integer mesesVigencia;

    @Column(nullable = false)
    private boolean activo;
}
