package com.plaza_vea.plaza.vea.stock.entidad;

import java.io.Serializable;
import java.util.Objects;

/** Clave compuesta de {@link Stock}: (sku_id, tienda_id). */
public class StockId implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long skuId;
    private Long tiendaId;

    public StockId() {
    }

    public StockId(Long skuId, Long tiendaId) {
        this.skuId = skuId;
        this.tiendaId = tiendaId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof StockId otra)) {
            return false;
        }
        return Objects.equals(skuId, otra.skuId) && Objects.equals(tiendaId, otra.tiendaId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(skuId, tiendaId);
    }
}
