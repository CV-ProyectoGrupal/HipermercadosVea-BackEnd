package com.plaza_vea.plaza.vea.catalogo.entidad;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class SkuServicioId implements Serializable {
    private Long skuId;
    private Long servicioId;
}
