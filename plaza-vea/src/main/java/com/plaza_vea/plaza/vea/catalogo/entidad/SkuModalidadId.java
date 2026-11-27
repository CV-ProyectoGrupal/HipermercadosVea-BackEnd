package com.plaza_vea.plaza.vea.catalogo.entidad;

import java.io.Serializable;
import java.util.Objects;

import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;

/** Clave compuesta de {@link SkuModalidad}. */
public class SkuModalidadId implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long skuId;
    private ModalidadEntrega modalidad;

    public SkuModalidadId() {
    }

    public SkuModalidadId(Long skuId, ModalidadEntrega modalidad) {
        this.skuId = skuId;
        this.modalidad = modalidad;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SkuModalidadId otra)) {
            return false;
        }
        return Objects.equals(skuId, otra.skuId) && modalidad == otra.modalidad;
    }

    @Override
    public int hashCode() {
        return Objects.hash(skuId, modalidad);
    }
}
