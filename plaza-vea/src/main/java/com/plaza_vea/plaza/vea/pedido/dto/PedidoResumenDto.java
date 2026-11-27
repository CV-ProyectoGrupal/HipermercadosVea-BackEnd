package com.plaza_vea.plaza.vea.pedido.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;

/** Resumen de un pedido para el listado "mis pedidos". */
public record PedidoResumenDto(
        Long id,
        String numero,
        String estado,
        BigDecimal subtotal,
        BigDecimal descuentoTotal,
        BigDecimal envioTotal,
        BigDecimal total,
        String moneda,
        Instant creadoEn,
        int cantidadLineas) {
}
