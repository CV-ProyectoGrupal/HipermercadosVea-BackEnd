package com.plaza_vea.plaza.vea.precios_promociones.entidad;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Medio de pago (tarjeta, app, efectivo...). */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "medio_pago")
public class MedioPago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String codigo;

    @Column(nullable = false)
    private String nombre;

    /** tarjeta_credito | tarjeta_debito | app | banca | efectivo */
    @Column(nullable = false)
    private String tipo;

    @Column(nullable = false)
    private boolean activo;
}
