package com.plaza_vea.plaza.vea.catalogo.entidad;

import java.io.Serializable;
import java.util.Objects;

/** Clave compuesta de {@link ColeccionSku}. */
public class ColeccionSkuId implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long coleccionId;
    private Long skuId;

    public ColeccionSkuId() {
    }

    public ColeccionSkuId(Long coleccionId, Long skuId) {
        this.coleccionId = coleccionId;
        this.skuId = skuId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ColeccionSkuId otra)) {
            return false;
        }
        return Objects.equals(coleccionId, otra.coleccionId) && Objects.equals(skuId, otra.skuId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(coleccionId, skuId);
    }
}
