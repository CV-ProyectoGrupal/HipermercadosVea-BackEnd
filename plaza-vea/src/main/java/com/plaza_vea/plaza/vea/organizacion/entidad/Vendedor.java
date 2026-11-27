package com.plaza_vea.plaza.vea.organizacion.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Vendedor de un producto: la tienda o un tercero marketplace. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "vendedor")
public class Vendedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "empresa_id")
    private Long empresaId;

    @Column(nullable = false)
    private String nombre;

    @Column(name = "es_marketplace", nullable = false)
    private boolean esMarketplace;

    @Column(nullable = false)
    private boolean activo;
}
