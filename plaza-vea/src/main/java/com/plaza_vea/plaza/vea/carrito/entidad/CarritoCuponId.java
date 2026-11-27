package com.plaza_vea.plaza.vea.carrito.entidad;

import java.io.Serializable;
import java.util.Objects;

/** Clave compuesta de {@link CarritoCupon}. */
public class CarritoCuponId implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long carritoId;
    private Long cuponId;

    public CarritoCuponId() {
    }

    public CarritoCuponId(Long carritoId, Long cuponId) {
        this.carritoId = carritoId;
        this.cuponId = cuponId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CarritoCuponId otra)) {
            return false;
        }
        return Objects.equals(carritoId, otra.carritoId) && Objects.equals(cuponId, otra.cuponId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(carritoId, cuponId);
    }
}
