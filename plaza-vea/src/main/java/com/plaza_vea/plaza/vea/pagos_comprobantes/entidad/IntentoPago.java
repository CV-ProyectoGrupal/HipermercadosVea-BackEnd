package com.plaza_vea.plaza.vea.pagos_comprobantes.entidad;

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

/**
 * Intento de pago contra la pasarela simulada.
 * CHECK: iniciado | aprobado | rechazado | abandonado.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "intento_pago")
public class IntentoPago {

    public static final String INICIADO = "iniciado";
    public static final String APROBADO = "aprobado";
    public static final String RECHAZADO = "rechazado";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pago_id", nullable = false)
    private Long pagoId;

    @Column(nullable = false)
    private String pasarela;

    /** iniciado | aprobado | rechazado | abandonado */
    @Column(nullable = false)
    private String estado;

    @Column(name = "codigo_respuesta")
    private String codigoRespuesta;

    private String mensaje;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn = Instant.now();
}
