package com.plaza_vea.plaza.vea.geografia_tiendas.entidad;

import java.time.LocalTime;
import java.time.LocalDate;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Ventana de entrega de una tienda para una modalidad y fecha, con cupo. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "slot_entrega", uniqueConstraints = @UniqueConstraint(
        name = "slot_entrega_tienda_id_modalidad_fecha_hora_inicio_key",
        columnNames = {"tienda_id", "modalidad", "fecha", "hora_inicio"}))
public class SlotEntrega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tienda_id", nullable = false)
    private Long tiendaId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "modalidad", nullable = false, columnDefinition = "modalidad_entrega")
    private ModalidadEntrega modalidad;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    @Column(nullable = false)
    private int capacidad;

    /** Cupos ya tomados. Se incrementa de forma atomica al reservar. */
    @Column(nullable = false)
    private int ocupados;

    @Column(nullable = false)
    private boolean activo;

    public int getCuposDisponibles() {
        return Math.max(capacidad - ocupados, 0);
    }

    public boolean tieneCupo() {
        return activo && ocupados < capacidad;
    }
}
