package com.plaza_vea.plaza.vea.entrega.entidad;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Tarifa de envio por modalidad, distrito (o sin distrito), tienda (o sin
 * tienda) y rango de volumen en cm3. Gana la mas especifica.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "tarifa_envio")
public class TarifaEnvio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Null = aplica a cualquier tienda. */
    @Column(name = "tienda_id")
    private Long tiendaId;

    /** Null = aplica a cualquier distrito. */
    @Column(name = "zona_id")
    private Long zonaId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "modalidad", nullable = false, columnDefinition = "modalidad_entrega")
    private ModalidadEntrega modalidad;

    @Column(name = "volumen_desde_cm3", nullable = false)
    private int volumenDesdeCm3;

    /** Null = sin limite superior. */
    @Column(name = "volumen_hasta_cm3")
    private Integer volumenHastaCm3;

    @Column(nullable = false)
    private java.math.BigDecimal costo;

    @Column(nullable = false)
    private boolean activa;

    public boolean cubreVolumen(int volumenCm3) {
        if (volumenCm3 < volumenDesdeCm3) {
            return false;
        }
        return volumenHastaCm3 == null || volumenCm3 <= volumenHastaCm3;
    }

    /**
     * Puntaje de especificidad: cuanto mas concreta sea la tarifa, mayor.
     * Tienda + distrito = 6, tienda o distrito = 3-4, generica = 0.
     */
    public int especificidad() {
        int puntos = 0;
        if (tiendaId != null) {
            puntos += 4;
        }
        if (zonaId != null) {
            puntos += 2;
        }
        return puntos;
    }
}
