package com.plaza_vea.plaza.vea.carrito.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Cupon aplicado a un carrito. Clave compuesta (carrito, cupon). */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "carrito_cupon")
@IdClass(CarritoCuponId.class)
public class CarritoCupon {

    @Id
    @Column(name = "carrito_id")
    private Long carritoId;

    @Id
    @Column(name = "cupon_id")
    private Long cuponId;
}
