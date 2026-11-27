package com.plaza_vea.plaza.vea.geografia_tiendas.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Relacion N:M entre tienda y negocio: que negocios atiende cada tienda. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tienda_negocio")
@IdClass(TiendaNegocioId.class)
public class TiendaNegocio {

    @Id
    @Column(name = "tienda_id")
    private Long tiendaId;

    @Id
    @Column(name = "negocio_id")
    private Long negocioId;
}
