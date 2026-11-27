package com.plaza_vea.plaza.vea.cliente.entidad;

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

/** Direccion guardada del cliente, usada para entrega a domicilio. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "direccion_cliente")
public class DireccionCliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @Column(name = "zona_id", nullable = false)
    private Long zonaId;

    private String alias;

    @Column(nullable = false)
    private String direccion;

    private String referencia;

    private BigDecimal latitud;

    private BigDecimal longitud;

    @Column(name = "es_predeterminada", nullable = false)
    private boolean esPredeterminada;

    @Column(nullable = false)
    private boolean activa = true;
}
