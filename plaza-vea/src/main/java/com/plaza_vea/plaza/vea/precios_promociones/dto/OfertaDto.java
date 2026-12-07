package com.plaza_vea.plaza.vea.precios_promociones.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record OfertaDto(
        String nombre,
        String tipo,
        BigDecimal valor,
        Instant iniciaEn,
        Instant terminaEn,
        boolean muestraCuentaRegresiva) {
}
