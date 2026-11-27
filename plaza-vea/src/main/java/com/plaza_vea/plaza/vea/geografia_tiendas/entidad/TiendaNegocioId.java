package com.plaza_vea.plaza.vea.geografia_tiendas.entidad;

import java.io.Serializable;
import java.util.Objects;

/** Clave compuesta de {@link TiendaNegocio}. */
public class TiendaNegocioId implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long tiendaId;
    private Long negocioId;

    public TiendaNegocioId() {
    }

    public TiendaNegocioId(Long tiendaId, Long negocioId) {
        this.tiendaId = tiendaId;
        this.negocioId = negocioId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TiendaNegocioId otra)) {
            return false;
        }
        return Objects.equals(tiendaId, otra.tiendaId) && Objects.equals(negocioId, otra.negocioId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tiendaId, negocioId);
    }
}
